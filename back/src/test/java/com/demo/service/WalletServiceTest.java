package com.demo.service;

import com.demo.dto.WalletResponse;
import com.demo.entity.StoreAccount;
import com.demo.entity.SysUser;
import com.demo.entity.Wallet;
import com.demo.mapper.StoreAccountMapper;
import com.demo.mapper.SysUserMapper;
import com.demo.mapper.WalletMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock private SysUserMapper sysUserMapper;
    @Mock private WalletMapper walletMapper;
    @Mock private StoreAccountMapper storeAccountMapper;
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        walletService = new WalletService(sysUserMapper, walletMapper, storeAccountMapper);
    }

    @Test
    void shouldReturnWalletDataWithAggregatedBalances() {
        // Given
        SysUser user = new SysUser();
        user.setId(1L);
        user.setStoreId(1L);
        user.setStoreName("朝阳旗舰店");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUserId(1L);
        wallet.setRechargeBalance(new BigDecimal("4380.50"));

        StoreAccount a1 = createAccount(1L, 1L, "朝阳旗舰店", "28000.00", "1200.00", "800.00");
        StoreAccount a2 = createAccount(2L, 2L, "海淀中心店", "20000.00", "1300.00", "700.00");

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(walletMapper.selectOne(any())).thenReturn(wallet);
        when(storeAccountMapper.selectList(any())).thenReturn(Arrays.asList(a1, a2));

        // When
        WalletResponse resp = walletService.getWalletData(1L);

        // Then
        assertEquals(1L, resp.getWalletId());
        assertEquals(0, new BigDecimal("4380.50").compareTo(resp.getRechargeBalance()));
        assertEquals(0, new BigDecimal("52380.50").compareTo(resp.getTotalBalance()));
        assertEquals(0, new BigDecimal("48000.00").compareTo(resp.getStoreBalanceTotal()));
        assertEquals(0, new BigDecimal("50880.50").compareTo(resp.getNeedRechargeTotal()));
        assertEquals(2, resp.getAccounts().size());
        assertEquals("朝阳旗舰店", resp.getAccounts().get(0).getStoreName());
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(sysUserMapper.selectOne(any())).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> walletService.getWalletData(999L));
        assertEquals("用户不存在", ex.getMessage());
    }

    @Test
    void shouldThrowWhenWalletNotFound() {
        SysUser user = new SysUser();
        user.setId(1L);
        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(walletMapper.selectOne(any())).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> walletService.getWalletData(1L));
        assertEquals("钱包不存在", ex.getMessage());
    }

    @Test
    void shouldHandleEmptyAccountList() {
        SysUser user = new SysUser();
        user.setId(1L);
        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setRechargeBalance(new BigDecimal("1000.00"));
        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(walletMapper.selectOne(any())).thenReturn(wallet);
        when(storeAccountMapper.selectList(any())).thenReturn(Collections.emptyList());

        WalletResponse resp = walletService.getWalletData(1L);

        assertEquals(0, new BigDecimal("1000.00").compareTo(resp.getTotalBalance()));
        assertEquals(0, BigDecimal.ZERO.compareTo(resp.getStoreBalanceTotal()));
        assertTrue(resp.getAccounts().isEmpty());
    }

    private StoreAccount createAccount(Long id, Long walletId, String name,
                                       String balance, String needRecharge, String pending) {
        StoreAccount a = new StoreAccount();
        a.setId(id);
        a.setWalletId(walletId);
        a.setStoreId(id);
        a.setStoreName(name);
        a.setBalance(new BigDecimal(balance));
        a.setNeedRecharge(new BigDecimal(needRecharge));
        a.setPendingPayment(new BigDecimal(pending));
        return a;
    }
}
