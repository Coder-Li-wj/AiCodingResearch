## ADDED Requirements

### Requirement: Wallet home page displays balance summary
The system SHALL display a wallet home page with a balance summary card showing total balance, store balance sum, recharge balance, and required recharge amount.

#### Scenario: User views wallet with multiple store accounts
- **WHEN** a logged-in franchise user navigates to /wallet
- **THEN** the page displays total balance calculated as sum of all store account balances plus recharge balance
- **AND** displays store balance sum as aggregate of all store account balances
- **AND** displays recharge account balance from the wallet record
- **AND** displays required recharge total as store balance sum + recharge balance - sum of pending payments

#### Scenario: Amount visibility toggle
- **WHEN** user clicks the eye icon next to "总余额"
- **THEN** all monetary values on the page switch between plain text and "****"
- **AND** the eye icon toggles between open and closed states

### Requirement: Wallet home page displays store account list
The system SHALL list all store accounts belonging to the current user's wallet, each showing store name, balance, required recharge, and pending payment amounts.

#### Scenario: User views account list
- **WHEN** a user with multiple store accounts opens the wallet page
- **THEN** each account card displays store name, current balance, required recharge amount, and pending payment amount

### Requirement: Wallet entry cards for sub-pages
The system SHALL display entry cards linking to "My Accounts" and "Bank Card Management" sub-pages with appropriate icons and "查看" buttons.

#### Scenario: Entry card display
- **WHEN** user views the wallet home page
- **THEN** two entry cards are displayed side by side with left-aligned title and "查看" button, right-aligned icon
- **AND** "My Accounts" card has a light red background
- **AND** "Bank Card Management" card has a light blue background

### Requirement: Sub-page navigation placeholder
The system SHALL show a toast message "功能开发中" when users tap any sub-page entry, withdraw, recharge, or detail button on the wallet page.

#### Scenario: User taps unsupported button
- **WHEN** user taps any action button (withdraw, recharge, account entry, bank card entry, bill details, transaction details)
- **THEN** a toast with "功能开发中" is displayed

### Requirement: Required recharge info tooltip
The system SHALL display the formula for calculating required recharge when users tap the info icon next to "需充值汇总".

#### Scenario: User taps info icon
- **WHEN** user clicks the ⓘ icon next to "需充值汇总"
- **THEN** a toast displays "需充值汇总 = 门店总余额 + 充值账号余额 - 总待缴金额"

### Requirement: Footer explanation text
The system SHALL display wallet terminology explanations at the bottom of the wallet page without a card container, with only the "说明" heading in bold.

#### Scenario: Explanation section rendering
- **WHEN** user scrolls to the bottom of the wallet page
- **THEN** 6 lines of explanation text are displayed with only the heading "说明" in bold font

### Requirement: Wallet home page visual styling
The system SHALL render the wallet page with a blue gradient background transitioning to #f1f1f1 at 150px, a blue-to-white smooth gradient balance card, and content-fit width buttons.

#### Scenario: Page background styling
- **WHEN** wallet page loads
- **THEN** overall background is a blue gradient (#3a7bd5 → #a0c8f8) ending at 150px with #f1f1f1 below
- **AND** the balance card has a smooth blue-to-white gradient transition

#### Scenario: Button styling
- **WHEN** wallet page renders
- **THEN** "一键提现" and "提现到门店" buttons have white background with blue border
- **AND** "充值" button has blue background with white text
- **AND** "查看" buttons in entry cards have white background with blue border
- **AND** all buttons are content-fit width

### Requirement: Backend wallet API
The system SHALL provide a GET /api/wallet endpoint that returns wallet data including computed balance totals and store account list for the authenticated user.

#### Scenario: Authenticated user requests wallet data
- **WHEN** an authenticated user sends GET request to /api/wallet
- **THEN** the response includes walletId, rechargeBalance, totalBalance (computed), storeBalanceTotal (computed), needRechargeTotal (computed), and an accounts array with each store's balance details

#### Scenario: Unauthenticated request
- **WHEN** a request without valid JWT token is sent to /api/wallet
- **THEN** the system returns HTTP 401

### Requirement: Wallet database schema
The system SHALL persist wallet data in two tables: wallet (per-user), and store_account (per-store, linked to wallet).

#### Scenario: Data model
- **WHEN** the database schema is applied
- **THEN** a wallet table exists with columns: id, user_id, recharge_balance, created_at, updated_at
- **AND** a store_account table exists with columns: id, wallet_id, store_id, store_name, balance, need_recharge, pending_payment, created_at, updated_at
