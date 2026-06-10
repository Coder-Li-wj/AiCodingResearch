package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.WalletResponse;
import com.demo.entity.StoreAccount;
import com.demo.entity.SysUser;
import com.demo.entity.Wallet;
import com.demo.mapper.StoreAccountMapper;
import com.demo.mapper.SysUserMapper;
import com.demo.mapper.WalletMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletService {

    private final SysUserMapper sysUserMapper;
    private final WalletMapper walletMapper;
    private final StoreAccountMapper storeAccountMapper;

    public WalletService(SysUserMapper sysUserMapper,
                         WalletMapper walletMapper,
                         StoreAccountMapper storeAccountMapper) {
        this.sysUserMapper = sysUserMapper;
        this.walletMapper = walletMapper;
        this.storeAccountMapper = storeAccountMapper;
    }

    public WalletResponse getWalletData(Long storeId) {
        // 1. storeId -> SysUser -> userId
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStoreId, storeId)
                        .last("LIMIT 1"));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. userId -> Wallet
        Wallet wallet = walletMapper.selectOne(
                new LambdaQueryWrapper<Wallet>()
                        .eq(Wallet::getUserId, user.getId())
                        .last("LIMIT 1"));
        if (wallet == null) {
            throw new RuntimeException("钱包不存在");
        }

        // 3. walletId -> StoreAccounts
        List<StoreAccount> accounts = storeAccountMapper.selectList(
                new LambdaQueryWrapper<StoreAccount>()
                        .eq(StoreAccount::getWalletId, wallet.getId()));

        // 4. Aggregate calculations
        BigDecimal storeBalanceTotal = accounts.stream()
                .map(StoreAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBalance = storeBalanceTotal.add(wallet.getRechargeBalance());

        BigDecimal pendingTotal = accounts.stream()
                .map(StoreAccount::getPendingPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal needRechargeTotal = totalBalance.subtract(pendingTotal);

        // 5. Build response
        WalletResponse resp = new WalletResponse();
        resp.setWalletId(wallet.getId());
        resp.setRechargeBalance(wallet.getRechargeBalance());
        resp.setTotalBalance(totalBalance);
        resp.setStoreBalanceTotal(storeBalanceTotal);
        resp.setNeedRechargeTotal(needRechargeTotal);

        List<WalletResponse.AccountInfo> accountInfos = accounts.stream()
                .map(a -> {
                    WalletResponse.AccountInfo info = new WalletResponse.AccountInfo();
                    info.setId(a.getId());
                    info.setStoreName(a.getStoreName());
                    info.setBalance(a.getBalance());
                    info.setNeedRecharge(a.getNeedRecharge());
                    info.setPendingPayment(a.getPendingPayment());
                    return info;
                })
                .collect(Collectors.toList());
        resp.setAccounts(accountInfos);

        return resp;
    }
}
