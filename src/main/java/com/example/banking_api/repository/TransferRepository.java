package com.example.banking_api.repository;

import com.example.banking_api.entity.TransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransferRepository extends JpaRepository<TransferEntity, Long> {

    @Query("""
            select transfer
            from TransferEntity transfer
            where transfer.fromAccount.id = :accountId
               or transfer.toAccount.id = :accountId
            order by transfer.createdAt desc
            """)
    List<TransferEntity> findAllByAccountId(@Param("accountId") Long accountId);
}
