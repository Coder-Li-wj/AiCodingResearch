## ADDED Requirements

### Requirement: Recharge dialog displays on button click
The system SHALL display a recharge reminder dialog when the user clicks the "充值" button on the wallet center page.

#### Scenario: User opens recharge dialog
- **WHEN** user clicks the "充值" button in the balance card triple-row section
- **THEN** a centered rounded popup appears with the title "充值提醒" in bold 18px
- **AND** the popup has a semi-transparent overlay mask

### Requirement: Recharge dialog shows greeting text
The dialog SHALL display greeting and notice text in #999 color, 14px font size.

#### Scenario: Greeting text rendering
- **WHEN** the recharge dialog is open
- **THEN** the first line displays "尊敬的加盟商朋友："
- **AND** the second line displays "由于银行的账号限制，目前只有开通了白名单的户名可进行充值打款。" with 2em text indent

### Requirement: Recharge dialog shows whitelist account names
The dialog SHALL display a table of whitelisted account names with a blue section header.

#### Scenario: Whitelist table rendering
- **WHEN** the recharge dialog is open
- **THEN** a blue (#1989fa) bold header reads "当前已开通白名单（可打款）的户名："
- **AND** a bordered table displays with no table header row
- **AND** each row has a bold "户名" label in the first column and a franchisee name in the second column
- **AND** rows alternate background colors (white / #f7f8fa zebra striping)
- **AND** all cell content is center-aligned

### Requirement: Recharge dialog shows bank transfer information
The dialog SHALL display fixed bank transfer details with copy functionality for the account number and account name.

#### Scenario: Bank info rendering
- **WHEN** the recharge dialog is open
- **THEN** a bold 16px heading displays "请复制以下内容前往银行APP转账"
- **AND** the following fields are displayed without background: 充值账号 (30206468399680), 账户名称 (广州市钱大妈农产品有限公司), 收款银行 (平安银行), 收款支行 (广州分行营业部)
- **AND** the "充值账号" row has a gray (#999) copy icon on the right
- **AND** the "账户名称" row has a gray (#999) copy icon on the right

#### Scenario: Copy account number
- **WHEN** user clicks the copy icon next to "充值账号"
- **THEN** "30206468399680" is copied to clipboard
- **AND** a success toast "复制成功" is displayed

#### Scenario: Copy account name
- **WHEN** user clicks the copy icon next to "账户名称"
- **THEN** "广州市钱大妈农产品有限公司" is copied to clipboard
- **AND** a success toast "复制成功" is displayed

### Requirement: Recharge dialog close behavior
The dialog SHALL close when the user clicks the "确定" button or taps the overlay mask.

#### Scenario: Close via confirm button
- **WHEN** user clicks the "确定" button at the bottom of the dialog
- **THEN** the dialog closes
- **AND** the button is full-width, blue (#1989fa) background, white text, 44px height, 22px border-radius

#### Scenario: Close via overlay
- **WHEN** user taps the semi-transparent overlay outside the dialog
- **THEN** the dialog closes
