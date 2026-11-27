package com.portfolio.e_commerceAPI.config;

import com.portfolio.e_commerceAPI.entities.Category;
import com.portfolio.e_commerceAPI.entities.Product;
import com.portfolio.e_commerceAPI.repositories.CategoryRepository;
import com.portfolio.e_commerceAPI.repositories.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@Order(2)
public class CatalogSeedConfig implements CommandLineRunner {

    private static final Map<String, String> IMAGE_URLS = Map.ofEntries(
            Map.entry("mouse sem fio hive glide pro", "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=700"),
            Map.entry("teclado mecanico hive tactile 75", "https://images.unsplash.com/photo-1777259113729-9bda92fb8ce8?w=700"),
            Map.entry("mousepad hive control xl", "https://images.unsplash.com/photo-1587749091716-f7b291a87f87?w=700"),
            Map.entry("headset hive sound core", "https://images.unsplash.com/photo-1610041321327-b794c052db27?w=700"),
            Map.entry("fone de ouvido hive buds air", "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=700"),
            Map.entry("caixa de som hive pulse 20", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=700"),
            Map.entry("monitor hive vision 27", "https://images.unsplash.com/photo-1666771410140-0573b232426e?w=700"),
            Map.entry("webcam hive clear 1080p", "https://images.unsplash.com/photo-1760348213920-d2a90ed705fd?w=700"),
            Map.entry("suporte para monitor hive ergo", "https://images.unsplash.com/photo-1705747075445-9b93f4d0984f?w=700"),
            Map.entry("hub usb-c hive 7 em 1", "https://images.unsplash.com/photo-1760462787555-f879bac5917d?w=700"),
            Map.entry("carregador gan hive 65w", "https://images.unsplash.com/photo-1763161786687-43d0c9babdf0?w=700"),
            Map.entry("organizador de cabos hive desk", "https://images.unsplash.com/photo-1760348213270-7cd00b8c3405?w=700")
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CatalogSeedConfig(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0 && productRepository.count() == 0) {
            seedCatalog();
        } else {
            System.out.println("Catalogo ja possui dados; seed de catalogo ignorado");
        }

        backfillImageUrls();
    }

    private void seedCatalog() {
        Category perifericos = saveCategory("Perifericos");
        Category audio = saveCategory("Audio");
        Category setupMonitores = saveCategory("Setup & Monitores");
        Category acessorios = saveCategory("Acessorios");

        productRepository.saveAll(List.of(
                product("Mouse Sem Fio Hive Glide Pro", "Mouse sem fio ergonomico com sensor de 26.000 DPI, 6 botoes programaveis, bateria de longa duracao e carregamento USB-C.", new BigDecimal("349.90"), 25, perifericos),
                product("Teclado Mecanico Hive Tactile 75", "Teclado mecanico compacto 75% com switches tactis, keycaps PBT doubleshot, RGB por tecla e conexao tri-mode (2.4GHz, Bluetooth e USB-C).", new BigDecimal("549.90"), 18, perifericos),
                product("Mousepad Hive Control XL", "Mousepad em tecido microfibra com base de borracha antiderrapante, tamanho 900x400mm e acabamento para controle preciso.", new BigDecimal("89.90"), 40, perifericos),
                product("Headset Hive Sound Core", "Headset over-ear com drivers de 50mm, cancelamento de ruido ativo, microfone omnidirecional retratil e bateria de ate 40 horas.", new BigDecimal("799.90"), 15, audio),
                product("Fone de Ouvido Hive Buds Air", "Fones intra-auriculares true wireless com ANC, audio espacial, case com carregamento sem fio e ate 32 horas de bateria total.", new BigDecimal("449.90"), 30, audio),
                product("Caixa de Som Hive Pulse 20", "Caixa de som portatil Bluetooth 5.3 com 20W RMS, graves profundos, certificacao IPX7 e ate 18 horas de reproducao.", new BigDecimal("299.90"), 22, audio),
                product("Monitor Hive Vision 27", "Monitor IPS 27 polegadas com resolucao QHD 2560x1440, taxa de 165Hz, HDR400, tempo de resposta de 1ms e ajuste de altura.", new BigDecimal("1899.90"), 10, setupMonitores),
                product("Webcam Hive Clear 1080p", "Webcam Full HD com autofocus, correcao automatica de luz, campo de visao de 90 graus e microfone estereo com cancelamento de ruido.", new BigDecimal("349.90"), 20, setupMonitores),
                product("Suporte para Monitor Hive Ergo", "Suporte articulado para monitores de 17 a 32 polegadas, ajuste de altura e inclinacao, instalacao sem furacao.", new BigDecimal("189.90"), 35, setupMonitores),
                product("Hub USB-C Hive 7 em 1", "Hub USB-C com 7 portas: HDMI 4K, 3x USB 3.0, leitor de cartao SD/microSD, Ethernet gigabit e Power Delivery de ate 100W.", new BigDecimal("279.90"), 28, acessorios),
                product("Carregador GaN Hive 65W", "Carregador GaN de 65W com 3 portas (2x USB-C e 1x USB-A), compatível com notebooks, tablets e smartphones.", new BigDecimal("199.90"), 45, acessorios),
                product("Organizador de Cabos Hive Desk", "Kit de organizacao de cabos com 10 canaletas, braçadeiras reutilizaveis e base adesiva para manter a mesa limpa.", new BigDecimal("49.90"), 60, acessorios)
        ));

        System.out.println("Seed de catalogo concluido: " + categoryRepository.count() + " categorias e " + productRepository.count() + " produtos criados");
    }

    private void backfillImageUrls() {
        List<Product> products = productRepository.findAll();
        boolean updated = false;

        for (Product product : products) {
            if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
                String imageUrl = IMAGE_URLS.get(normalizeName(product.getName()));
                if (imageUrl != null) {
                    product.setImageUrl(imageUrl);
                    updated = true;
                }
            }
        }

        if (updated) {
            productRepository.saveAll(products);
            System.out.println("Seed de catalogo: imageUrl preenchida para produtos existentes");
        }
    }

    private String normalizeName(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    private Category saveCategory(String name) {
        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }

    private Product product(String name, String description, BigDecimal price, Integer stock, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setImageUrl(IMAGE_URLS.get(normalizeName(name)));
        product.setCategory(category);
        return product;
    }
}
