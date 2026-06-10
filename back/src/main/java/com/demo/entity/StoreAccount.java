package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("store_account")
public class StoreAccount {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long walletId;
    private Long storeId;
    private String storeName;
    private BigDecimal balance;
    private BigDecimal needRecharge;
    private BigDecimal pendingPayment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public BigDecimal getNeedRecharge() { return needRecharge; }
    public void setNeedRecharge(BigDecimal needRecharge) { this.needRecharge = needRecharge; }
    public BigDecimal getPendingPayment() { return pendingPayment; }
    public void setPendingPayment(BigDecimal pendingPayment) { this.pendingPayment = pendingPayment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
