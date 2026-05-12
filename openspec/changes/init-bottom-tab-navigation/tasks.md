## 1. 项目初始化

- [ ] 1.1 使用 Vite 创建 Vue 3 项目，选择 TypeScript 模板
- [ ] 1.2 安装依赖：vant@^4、@vant/auto-import-resolver、vue-router@4、pinia
- [ ] 1.3 安装开发依赖：unplugin-vue-components（Vant 按需引入）、@vant/auto-import-resolver

## 2. 页面组件与路由

- [ ] 2.1 创建 views/ 目录，新建 HomePage、StorePage、MessagesPage、ProfilePage 四个占位组件
- [ ] 2.2 各占位组件设置不同背景颜色（首页 #E3F2FD、门店 #E8F5E9、消息 #FFF3E0、我的 #F3E5F5）
- [ ] 2.3 创建 router/index.ts，配置 History 模式路由，四个标签页对应以下路由：
  - /home → HomePage
  - /store → StorePage
  - /messages → MessagesPage
  - /profile → ProfilePage
  - / 重定向到 /home

## 3. 状态管理

- [ ] 3.1 创建 stores/ 目录，新建 tabbar.ts store，管理当前激活标签索引状态
- [ ] 3.2 在 main.ts 中注册 Pinia 实例

## 4. 底部标签栏集成

- [ ] 4.1 改造 App.vue：顶部放 \<router-view\>，底部放 Vant \<van-tabbar\>
- [ ] 4.2 配置 4 个 \<van-tabbar-item\>，分别绑定首页（home-o）、门店（shop-o）、消息（chat-o）、我的（user-o）图标
- [ ] 4.3 标签栏的 model-value 与 Pinia store 中的激活索引绑定，通过 watch 联动路由切换

## 5. 验证

- [ ] 5.1 启动开发服务器，验证 4 个标签切换是否正常，页面是否显示对应颜色背景
- [ ] 5.2 验证默认进入应用时首页是否激活
- [ ] 5.3 验证标签栏是否固定在页面底部
- [ ] 5.4 验证 URL 路径为 History 模式（无 # 符号）
- [ ] 5.5 验证 Pinia devtools 中 tabbar store 状态是否随标签切换更新
