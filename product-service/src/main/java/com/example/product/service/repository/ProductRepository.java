package com.example.product.service.repository;

import com.example.product.service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByName(String name);

//    @Modifying(clearAutomatically = true, flushAutomatically = true)
//    @Query("""
//    update Product p
//       set p.stock = p.stock - :qty
//     where p.id = :id and p.stock >= :qty
//  """)
//    int decreaseIfEnough(@Param("id") Long id, @Param("qty") int qty);
//
//    @Modifying(clearAutomatically = true, flushAutomatically = true)
//    @Query("update Product p set p.stock = p.stock + :qty where p.id = :id")
//    int increase(@Param("id") Long id, @Param("qty") int qty);
//

/*
  NOT:
  decreaseIfEnough(...) JPA'da executeUpdate() çağırır ve ETKİLENEN SATIR SAYISINI döndürür.
  Tekil id üzerinde çalıştığımız için sonuç yalnızca 0 veya 1 olur:
    u == 1  → stok düşürüldü
    u == 0  → ürün yok veya stok yetersiz
*/
}

