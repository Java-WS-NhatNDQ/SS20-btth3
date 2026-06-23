package com.re.btth3.repository;

import com.re.btth3.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @Query("SELECT po FROM PurchaseOrder po JOIN FETCH po.items WHERE po.user.id = :userId")
    List<PurchaseOrder> findByUserIdWithItems(@Param("userId") Long userId);
}
