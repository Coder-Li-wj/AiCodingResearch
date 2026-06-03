# login-page-ui Specification

## Purpose

定义登录页面的 UI 视觉规范：插画视觉风设计，包含渐变装饰头部、毛玻璃 Logo、原生输入框表单卡片、渐变登录按钮以及装饰元素。

## Requirements

### Requirement: Gradient decorative header

登录页面顶部 SHALL 展示蓝色渐变（160deg, #1677ff → #4096ff → #69b1ff → #bae0ff）背景区，包含三个半透明装饰光斑、毛玻璃 Logo 图标、主标题、英文副标题和装饰分隔线。

#### Scenario: Header displays correctly

- **WHEN** 用户访问登录页面
- **THEN** 页面顶部展示完整的渐变装饰头部，包含光斑、Logo、中英文标题和分隔线

### Requirement: Glassmorphism logo icon

Logo 图标 SHALL 使用毛玻璃效果（半透明白底 + `backdrop-filter: blur(10px)` + 半透明白色边框 + 圆角 24px），80×80px。

#### Scenario: Logo renders with glassmorphism effect

- **WHEN** 登录页面渲染完成
- **THEN** Logo 图标呈现毛玻璃视觉效果，位于头部居中

### Requirement: Form card with icon-prefixed inputs

表单卡片 SHALL 以白色背景、圆角 16px、向上偏移 16px 悬浮于渐变区下方。输入框使用原生 input，包含 emoji 图标前缀（👤/🔒）、灰底（#f7f8fc）、边框（#eef0f5），获取焦点时边框变为 #1677ff。

#### Scenario: Input fields render with icon prefix

- **WHEN** 登录页面渲染完成
- **THEN** 用户名输入框左侧显示 👤 图标，密码输入框左侧显示 🔒 图标

#### Scenario: Input focus border change

- **WHEN** 用户点击输入框获得焦点
- **THEN** 输入框边框颜色变为 #1677ff

### Requirement: Gradient login button

登录按钮 SHALL 使用 van-button，宽 100%、高 48px，蓝色渐变背景（#1677ff → #4096ff），圆角 12px，白色文字，带阴影（`0 6px 20px rgba(22,119,255,0.3)`）。按钮 active 时阴影加深并微向下位移 1px。

#### Scenario: Login button renders with gradient

- **WHEN** 登录页面渲染完成
- **THEN** 登录按钮展示蓝色渐变背景和投影效果

#### Scenario: Login button shows loading state

- **WHEN** 用户点击登录按钮且请求进行中
- **THEN** 按钮显示 loading 动画和"登录中..."文字，不可重复点击

### Requirement: Forgot password and register links

表单卡片中 SHALL 包含右对齐的"忘记密码？"链接（11px, #1677ff）和底部居中的"还没有账号？立即注册"引导文案。

#### Scenario: Auxiliary links are visible

- **WHEN** 登录页面渲染完成
- **THEN** "忘记密码？"和"还没有账号？立即注册"链接正常显示

### Requirement: Error message display

登录失败时 SHALL 在输入框和按钮之间显示错误提示，红色卡片（#fff2f0 背景 + #ff4d4f 文字），圆角 8px。错误提示使用 visibility 控制显隐，始终占位以避免布局抖动。

#### Scenario: Error message shown on login failure

- **WHEN** 登录请求失败（如用户名密码错误）
- **THEN** 表单中显示红色背景的错误提示信息

### Requirement: Bottom decorative dots

表单卡片下方 SHALL 展示三个横排装饰圆点（8px 直径，颜色 #1677ff，透明度依次递减 0.2/0.15/0.1）。

#### Scenario: Decorative dots render

- **WHEN** 登录页面渲染完成
- **THEN** 底部显示三个半透明蓝色装饰圆点

### Requirement: Business logic preservation

登录页面的业务逻辑 SHALL 保持不变：表单校验（空用户名/密码检查）、loading 状态管理、错误信息展示、调用 auth store 登录方法、成功后 router.replace('/')。

#### Scenario: Empty username validation

- **WHEN** 用户不输入用户名点击登录
- **THEN** 显示"请输入用户名"错误提示

#### Scenario: Login success redirect

- **WHEN** 登录请求成功
- **THEN** 页面跳转至首页 `/`
