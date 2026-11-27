package com.portfolio.e_commerceAPI;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.e_commerceAPI.dtos.CategoryRequestDTO;
import com.portfolio.e_commerceAPI.entities.Category;
import com.portfolio.e_commerceAPI.entities.Product;
import com.portfolio.e_commerceAPI.entities.User;
import com.portfolio.e_commerceAPI.entities.enums.Role;
import com.portfolio.e_commerceAPI.repositories.CartItemRepository;
import com.portfolio.e_commerceAPI.repositories.CartRepository;
import com.portfolio.e_commerceAPI.repositories.CategoryRepository;
import com.portfolio.e_commerceAPI.repositories.OrderItemRepository;
import com.portfolio.e_commerceAPI.repositories.OrderRepository;
import com.portfolio.e_commerceAPI.repositories.ProductRepository;
import com.portfolio.e_commerceAPI.repositories.UserRepository;
import com.portfolio.e_commerceAPI.security.JwtService;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BusinessRulesIntegrationTest {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Value("${local.server.port}")
    private int port;

    private String baseUrl;
    private String tokenAdmin;
    private String tokenUser;
    private Long categoriaId;
    private Long produtoId;

    @BeforeEach
    void setUp() throws Exception {
        baseUrl = "http://localhost:" + port;

        // Limpeza entre testes (ordem inversa de FK)
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        Category categoria = categoryRepository.save(new Category(new CategoryRequestDTO("Eletrônicos")));
        categoriaId = categoria.getId();

        Product produto = new Product();
        produto.setName("Smartphone");
        produto.setDescription("Um celular moderno");
        produto.setPrice(BigDecimal.valueOf(1500.00));
        produto.setStock(10);
        produto.setCategory(categoria);
        produto = productRepository.save(produto);
        produtoId = produto.getId();

        User admin = new User();
        admin.setName("Admin Teste");
        admin.setEmail("admin@teste.com");
        admin.setPassword(passwordEncoder.encode("senha123"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        User user = new User();
        user.setName("Usuario Comum");
        user.setEmail("user@teste.com");
        user.setPassword(passwordEncoder.encode("senha123"));
        user.setRole(Role.USER);
        userRepository.save(user);

        // Obtém tokens via fluxo real de login
        tokenAdmin = login("admin@teste.com", "senha123");
        tokenUser = login("user@teste.com", "senha123");
    }

    private String login(String email, String senha) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", senha);

        ResponseEntity<String> response = exchange(
                baseUrl + "/auth/login",
                HttpMethod.POST,
                entity(body, headers)
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        String token = objectMapper.readTree(response.getBody()).path("token").asText();
        assertFalse(token.isEmpty());
        return token;
    }

    private ResponseEntity<String> register(String name, String email, String password, String role) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", password);
        body.put("role", role);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return exchange(baseUrl + "/auth/register", HttpMethod.POST, entity(body, headers));
    }

    private ResponseEntity<String> addToCart(String token, Long productId, int quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("productId", productId);
        body.put("quantity", quantity);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);

        return exchange(baseUrl + "/cart/items", HttpMethod.POST, entity(body, headers));
    }

    private ResponseEntity<String> exchange(String url, HttpMethod method, HttpEntity<?> entity) {
        try {
            return restTemplate.exchange(url, method, entity, String.class);
        } catch (HttpClientErrorException ex) {
            HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
            return new ResponseEntity<>(ex.getResponseBodyAsString(), status);
        }
    }

    private HttpEntity<Map<String, Object>> entity(Map<String, Object> body, HttpHeaders headers) {
        if (headers == null) {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return new HttpEntity<>(body, headers);
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);
        return headers;
    }

    @Test
    void deveCadastrarEFazerLoginComJWT() throws Exception {
        ResponseEntity<String> registerResponse = register(
                "Novo Usuario", "novo@teste.com", "senha123", "USER"
        );
        assertEquals(HttpStatus.CREATED, registerResponse.getStatusCode());

        String token = login("novo@teste.com", "senha123");
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("novo@teste.com", jwtService.extractEmail(token));
        assertEquals("USER", jwtService.extractRole(token));
        assertNotNull(jwtService.extractUserId(token));

        ResponseEntity<String> cartResponse = exchange(
                baseUrl + "/cart",
                HttpMethod.GET,
                entity(null, authHeaders(token))
        );
        assertEquals(HttpStatus.OK, cartResponse.getStatusCode());
    }

    @Test
    void naoDeveAceitarJWTComAssinaturaAlterada() throws Exception {
        String token = login("user@teste.com", "senha123");

        ResponseEntity<String> response = exchange(
                baseUrl + "/cart",
                HttpMethod.GET,
                entity(null, authHeaders(token + "x"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void naoDevePermitirCadastroComEmailDuplicado() {
        ResponseEntity<String> response = register(
                "Outro Nome", "admin@teste.com", "senha123", "USER"
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void naoDevePermitirCadastroComPapelADMINPelaAPIPublica() {
        ResponseEntity<String> response = register(
                "Falso Admin", "falso@teste.com", "senha123", "ADMIN"
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void naoDevePermitirCheckoutComEstoqueInsuficiente() {
        ResponseEntity<String> cartResponse = addToCart(tokenUser, produtoId, 3);
        assertEquals(HttpStatus.OK, cartResponse.getStatusCode());

        Product produto = productRepository.findById(produtoId).orElseThrow();
        produto.setStock(2);
        productRepository.save(produto);

        ResponseEntity<String> response = exchange(
                baseUrl + "/orders/checkout",
                HttpMethod.POST,
                entity(null, authHeaders(tokenUser))
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Product produtoAtualizado = productRepository.findById(produtoId).orElseThrow();
        assertEquals(2, produtoAtualizado.getStock());
        assertEquals(0, orderRepository.count());
        assertEquals(1, cartItemRepository.count());
    }

    @Test
    void deveBaixarEstoqueAposCheckoutComSucesso() throws Exception {
        ResponseEntity<String> cartResponse = addToCart(tokenUser, produtoId, 3);
        assertEquals(HttpStatus.OK, cartResponse.getStatusCode());

        ResponseEntity<String> checkoutResponse = exchange(
                baseUrl + "/orders/checkout",
                HttpMethod.POST,
                entity(null, authHeaders(tokenUser))
        );

        assertEquals(HttpStatus.CREATED, checkoutResponse.getStatusCode());

        Product produto = productRepository.findById(produtoId).orElseThrow();
        assertEquals(7, produto.getStock());

        Long pedidoId = objectMapper.readTree(checkoutResponse.getBody()).path("id").asLong();
        assertNotNull(pedidoId);
    }

    @Test
    void naoDevePermitirUsuarioVerPedidoDeOutroUsuario() throws Exception {
        ResponseEntity<String> cartResponse = addToCart(tokenUser, produtoId, 1);
        assertEquals(HttpStatus.OK, cartResponse.getStatusCode());

        ResponseEntity<String> checkoutResponse = exchange(
                baseUrl + "/orders/checkout",
                HttpMethod.POST,
                entity(null, authHeaders(tokenUser))
        );
        assertEquals(HttpStatus.CREATED, checkoutResponse.getStatusCode());

        Long pedidoId = objectMapper.readTree(checkoutResponse.getBody()).path("id").asLong();

        ResponseEntity<String> registerResponse = register(
                "Outro Usuario", "outro@teste.com", "senha123", "USER"
        );
        assertEquals(HttpStatus.CREATED, registerResponse.getStatusCode());

        String tokenOutro = login("outro@teste.com", "senha123");

        ResponseEntity<String> response = exchange(
                baseUrl + "/orders/" + pedidoId,
                HttpMethod.GET,
                entity(null, authHeaders(tokenOutro))
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void naoDevePermitirUsuarioComumCriarProduto() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "Produto X");
        body.put("description", "Descricao");
        body.put("price", BigDecimal.valueOf(100.00));
        body.put("stock", 5);
        body.put("categoryId", categoriaId);

        ResponseEntity<String> response = exchange(
                baseUrl + "/products",
                HttpMethod.POST,
                entity(body, authHeaders(tokenUser))
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void devePermitirAdminCriarProduto() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "Produto Admin");
        body.put("description", "Descricao admin");
        body.put("price", BigDecimal.valueOf(200.00));
        body.put("stock", 5);
        body.put("categoryId", categoriaId);

        ResponseEntity<String> response = exchange(
                baseUrl + "/products",
                HttpMethod.POST,
                entity(body, authHeaders(tokenAdmin))
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }
}
