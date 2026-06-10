package com.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public class WalletResponse {
    private Long walletId;
    private BigDecimal rechargeBalance;
    private BigDecimal totalBalance;
    private BigDecimal storeBalanceTotal;
    private BigDecimal needRechargeTotal;
    private List<AccountInfo> accounts;

    public static class AccountInfo {
        private Long id;
        private String storeName;
        private BigDecimal balance;
        private BigDecimal needRecharge;
        private BigDecimal pendingPayment;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStoreName() { return storeName; }
        public void setStoreName(String storeName) { this.storeName = storeName; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public BigDecimal getNeedRecharge() { return needRecharge; }
        public void setNeedRecharge(BigDecimal needRecharge) { this.needRecharge = needRecharge; }
        public BigDecimal getPendingPayment() { return pendingPayment; }
        public void setPendingPayment(BigDecimal pendingPayment) { this.pendingPayment = pendingPayment; }
    }

    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public BigDecimal getRechargeBalance() { return rechargeBalance; }
    public void setRechargeBalance(BigDecimal rechargeBalance) { this.rechargeBalance = rechargeBalance; }
    public BigDecimal getTotalBalance() { return totalBalance; }
    public void setTotalBalance(BigDecimal totalBalance) { this.totalBalance = totalBalance; }
    public BigDecimal getStoreBalanceTotal() { return storeBalanceTotal; }
    public void setStoreBalanceTotal(BigDecimal storeBalanceTotal) { this.storeBalanceTotal = storeBalanceTotal; }
    public BigDecimal getNeedRechargeTotal() { return needRechargeTotal; }
    public void setNeedRechargeTotal(BigDecimal needRechargeTotal) { this.needRechargeTotal = needRechargeTotal; }
    public List<AccountInfo> getAccounts() { return accounts; }
    public void setAccounts(List<AccountInfo> accounts) { this.accounts = accounts; }
}
