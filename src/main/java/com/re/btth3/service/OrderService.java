package com.re.btth3.service;

import com.re.btth3.dto.OrderSummaryDTO;
import com.re.btth3.entity.AppUser;
import com.re.btth3.entity.OrderStatus;
import com.re.btth3.entity.PurchaseOrder;
import com.re.btth3.repository.AppUserRepository;
import com.re.btth3.repository.PurchaseOrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderService(PurchaseOrderRepository purchaseOrderRepository,
                        AppUserRepository appUserRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional(readOnly = true)
    public OrderSummaryDTO getMySummary() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<PurchaseOrder> orders = purchaseOrderRepository.findByUserIdWithItems(user.getId());

        double totalSpent = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
