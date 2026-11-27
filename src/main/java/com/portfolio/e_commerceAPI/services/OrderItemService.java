package com.portfolio.e_commerceAPI.services;

import com.portfolio.e_commerceAPI.Exceptions.BusinessRuleException;
import com.portfolio.e_commerceAPI.Exceptions.ResourceNotFoundException;
import com.portfolio.e_commerceAPI.dtos.OrderItemResponseDTO;
import com.portfolio.e_commerceAPI.dtos.OrderItemUpdateDTO;
import com.portfolio.e_commerceAPI.entities.Order;
import com.portfolio.e_commerceAPI.entities.OrderItem;
import com.portfolio.e_commerceAPI.dtos.OrderItemRequestDTO;
import com.portfolio.e_commerceAPI.entities.Product;
import com.portfolio.e_commerceAPI.repositories.OrderItemRepository;
import com.portfolio.e_commerceAPI.repositories.OrderRepository;
import com.portfolio.e_commerceAPI.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderItemService(OrderItemRepository orderItemRepository, OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderItemResponseDTO create(OrderItemRequestDTO inputData, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
        return create(inputData, order);
    }

    @Transactional
    public OrderItemResponseDTO create(OrderItemRequestDTO inputData, Order order) {
        Long productId = inputData.productId();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product não encontrado"));

        OrderItem orderItem = new OrderItem();
        orderItem.setQuantity(inputData.quantity());
        if (orderItem.getQuantity() <= 0){
            throw new BusinessRuleException("não pode criar um item com quantidade menor ou igual a zero");
        }

        if (product.getStock() < orderItem.getQuantity()) {
            throw new BusinessRuleException("Estoque insuficiente para o produto: " + product.getName());
        }
            int stock = product.getStock() - orderItem.getQuantity();
            product.setStock(stock);

        productRepository.save(product);
            orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setPrice(product.getPrice());
        OrderItem orderItemSalvo = orderItemRepository.save(orderItem);
        return new OrderItemResponseDTO(orderItemSalvo);
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponseDTO> listAll(){
        List<OrderItem> orderItens = orderItemRepository.findAll();
        return orderItens.stream()
                .map(OrderItemResponseDTO::new)
                .toList();
    }
    @Transactional(readOnly = true)
    public OrderItemResponseDTO findById(Long id){
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem não encontrado"));
        return new OrderItemResponseDTO(orderItem);
    }
    @Transactional
    public OrderItemResponseDTO update(Long id, OrderItemUpdateDTO inputData){
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem não encontrado"));

        int dif = inputData.quantity() - orderItem.getQuantity();

        if (dif > orderItem.getProduct().getStock()) {
            throw new BusinessRuleException("Estoque insuficiente");
        }
        orderItem.getProduct().setStock(orderItem.getProduct().getStock() - dif);

        orderItem.setQuantity(inputData.quantity());

        OrderItem orderItemAtualizada = orderItemRepository.save(orderItem);

        return new OrderItemResponseDTO(orderItemAtualizada);
    }
    @Transactional
    public void delete(Long id){
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem não encontrado"));
        orderItem.getProduct().setStock(orderItem.getQuantity() + orderItem.getProduct().getStock() );
        orderItemRepository.delete(orderItem);
    }
}
