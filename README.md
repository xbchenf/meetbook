# plugin 安装使用
## 一、plugin 是什么

Plugin（插件）是 Claude Code 的扩展机制，支持三种扩展形式：

| 扩展类型 | 说明 | 存放位置 |
|---------|------|---------|
| **Commands**（斜杠命令） | 用户手动触发的命令，如 `/commit`、`/code-review` | `commands/` 目录 |
| **Skills**（技能） | AI 自动识别场景后触发的上下文指导，无需手动调用 | `skills/` 目录 |
| **Hooks**（钩子） | 特定事件自动触发的操作，如 `SessionStart`、`Edit`、`PreToolUse` | `.claude-plugin/plugin.json` 中配置 |

此外，插件还可以包含 **MCP 服务器配置**（`.mcp.json`）和 **Subagents**（子代理），丰富 Claude Code 的集成能力。

### 本地插件 vs marketplace 插件

| 方式 | 适用场景 |
|------|---------|
| **本地插件** | 团队内部共享的开发规范、项目专属命令 |
| **marketplace 插件** | 从远程仓库安装社区/官方维护的插件 |

## 二、plugin管理

### 1、本地安装 plugin

**创建本地插件**：在 `.claude/plugins/` 目录下按规范结构创建插件文件

```bash
# 本地插件结构示例
.claude/plugins/
└── my-local-plugin/
    ├── .claude-plugin/
    │   └── plugin.json          # 插件元数据（name、hooks、commands 声明等）
    ├── commands/
    │   └── my-command.md        # 斜杠命令定义
    └── skills/
        └── my-skill/
            └── SKILL.md         # 技能定义
```

**加载本地插件**：
- Claude Code 会自动发现 `.claude/plugins/` 下的插件，无需手动注册
- 也可以从外部路径安装本地插件：

```bash
/plugin install ./path/to/plugin   # 从本地路径安装
```

本地插件不需要 marketplace，适合团队内部共享的开发规范、项目专属命令等场景。

### 2、远程安装 plugin

#### 2.1 添加marketplace

指令：/plugin marketplace add https://github.com/anthropics/claude-plugins-official.git

常用 marketplace：

| marketplace | 添加指令 | 说明 |
|------------|---------|------|
| **claude-plugins-official** | `/plugin marketplace add https://github.com/anthropics/claude-plugins-official.git` | Anthropic 官方维护，收录 50+ 插件（含官方插件、外部集成、社区热门如 superpowers 系列） |


#### 2.2 管理marketplace

·列出marketplace: /plugin marketplace list
·更新marketplace: /plugin marketplace update marketplace-name
·移除marketplace: /plugin marketplace remove marketplace-name

#### 2.3 管理plugin

·安装plugin:
    安装在用户级别：/plugin install plugin-name@marketplace-name
    安装在项目级别: /plugin install plugin-name@marketplace-name --scope project

·移除plugin:
    移除用户级别的plugin: /plugin uninstall plugin-name@marketplace-name
    移除项目级别的plugin: /plugin uninstall plugin-name@marketplace-name --scope project

·列出已安装plugin: /plugin list
·更新plugin: /plugin update plugin-name@marketplace-name
·禁用plugin: /plugin disable plugin-name@marketplace-name
·启用plugin: /plugin enable plugin-name@marketplace-name


## 三、官方插件推荐 (claude-plugins-official)

# claude-plugins-official 开发人员常用插件介绍

该市场收录 **50+ 个插件**，以下按类别整理开发人员最常用的插件：

---

## 🔧 1、代码审查与质量

| 插件                    | 说明                                                                                                                       |
| ----------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| **`code-review`**       | 自动化 PR 审查，启动 4 个并行 Agent 从不同角度审计代码（CLAUDE.md 合规、正确性、安全性、可维护性），基于置信度评分过滤误报 |
| **`pr-review-toolkit`** | 6 个专业审查 Agent 合集：注释分析、测试覆盖、错误处理、类型设计、代码质量、代码简化                                        |
| **`code-simplifier`**   | 审查变更代码的重用性、简化、效率优化，自动应用修复（专注质量，不查找 bug）                                                 |
| **`security-guidance`** | 三层安全审查：① 模式警告（Edit/Write 时正则检查 ~25 种危险模式）② LLM diff 审查 ③ Agentic commit 审查（跨文件数据流追踪）  |

## 💻 2、语言服务器 (LSP) — 代码智能

提供智能补全、跳转定义、错误诊断等 IDE 级体验：

| 插件                    | 语言                                |
| ----------------------- | ----------------------------------- |
| **`typescript-lsp`**    | TypeScript / JavaScript / TSX / JSX |
| **`pyright-lsp`**       | Python（静态类型检查 + 代码智能）   |
| **`gopls-lsp`**         | Go                                  |
| **`rust-analyzer-lsp`** | Rust                                |
| **`jdtls-lsp`**         | Java（Eclipse JDT.LS）              |
| **`csharp-lsp`**        | C#                                  |
| **`clangd-lsp`**        | C / C++                             |
| **`kotlin-lsp`**        | Kotlin                              |
| **`swift-lsp`**         | Swift（SourceKit-LSP）              |
| **`ruby-lsp`**          | Ruby                                |
| **`php-lsp`**           | PHP（Intelephense）                 |
| **`lua-lsp`**           | Lua                                 |

## 🚀 3、开发工作流

| 插件                     | 说明                                                                                                         |
| ------------------------ | ------------------------------------------------------------------------------------------------------------ |
| **`feature-dev`**        | 结构化 7 阶段功能开发流程：理解代码库 → 澄清需求 → 架构设计 → 实现 → 质量审查                                |
| **`commit-commands`**    | 一键 `/commit`、`/push`、`/pr` 自动化 Git 工作流，自动生成符合仓库风格的 commit message                      |
| **`code-modernization`** | 遗留系统现代化改造工作流（COBOL / 旧 Java / 单体应用到现代技术栈），评估 → 规则提取 → 架构重设 → 转换 → 加固 |
| **`ralph-loop`**         | Ralph Wiggum 迭代开发法：通过 Stop hook 拦截退出，自动循环改进代码直到完成                                   |

## 🏗️ 4、SDK 与插件开发

| 插件                 | 说明                                                                                                   |
| -------------------- | ------------------------------------------------------------------------------------------------------ |
| **`agent-sdk-dev`**  | Claude Agent SDK 开发全流程：脚手架创建、验证最佳实践、自动安装最新 SDK                                |
| **`mcp-server-dev`** | MCP 服务器开发三件套：`build-mcp-server`（入口）、`build-mcp-app`（UI 组件）、`build-mcpb`（打包分发） |
| **`plugin-dev`**     | 插件开发工具包：7 个专业技能覆盖 hooks、MCP 集成、插件结构、设置、命令、Agent、skill 开发              |
| **`mcp-tunnels`**    | 通过 Anthropic MCP Tunnel 安全连接内网 MCP 服务器，无需开放入站端口                                    |

## 🎨 5、前端开发

| 插件                  | 说明                                                                            |
| --------------------- | ------------------------------------------------------------------------------- |
| **`frontend-design`** | 生成有辨识度的生产级前端界面，避免通用 AI 美学，包含大胆的排版、配色和动画      |
| **`playground`**      | 创建交互式 HTML 体验工具，包含控件 + 实时预览 + Prompt 复制，适合参数探索类场景 |

## 🔗 6、外部集成 (external_plugins)

| 插件                                            | 说明                                            |
| ----------------------------------------------- | ----------------------------------------------- |
| **`github`** / **`gitlab`**                     | GitHub / GitLab 集成                            |
| **`playwright`**                                | 浏览器自动化测试                                |
| **`linear`**                                    | Linear 项目管理集成                             |
| **`greptile`**                                  | AI 代码审查平台集成                             |
| **`context7`**                                  | 实时文档查询集成                                |
| **`serena`**                                    | 代码理解 Agent                                  |
| **`firebase`**                                  | Firebase 集成                                   |
| **`terraform`**                                 | 基础设施即代码支持                              |
| **`laravel-boost`**                             | Laravel 框架加速                                |
| **`discord`** / **`telegram`** / **`imessage`** | 消息渠道集成（在聊天工具中与 Claude Code 交互） |
| **`asana`**                                     | Asana 项目管理集成                              |

## ⚙️ 7、配置与辅助

| 插件                             | 说明                                                                                     |
| -------------------------------- | ---------------------------------------------------------------------------------------- |
| **`claude-code-setup`**          | 分析代码库并推荐自动化配置（MCP Server、Skills、Hooks、Subagents）                       |
| **`claude-md-management`**       | CLAUDE.md 文件的审计、维护和会话学习捕获                                                 |
| **`hookify`**                    | 不用手写 JSON，用 Markdown 轻松创建自定义 hooks                                          |
| **`skill-creator`**              | 创建、改进和基准测试 Skills                                                              |
| **`explanatory-output-style`**   | Claude 解释实现选择、代码库模式和决策权衡，学习新技术时很有用（SessionStart hook 注入）   |
| **`learning-output-style`**      | 学习模式——Claude 在关键决策点引导你手写 5-10 行代码，合并了 explanatory 功能             |
| **`session-report`**             | 会话摘要报告，回顾每次会话完成了什么                                                     |

## 🚀 8、开发增强与效率

| 插件 | 说明 |
|------|------|
| **`superpowers`** | 核心技能包：20+ 个 battle-tested skills，覆盖 TDD、调试、代码审查、协作。提供 `/brainstorm`、`/write-plan`、`/execute-plan` 三个斜杠命令，形成"头脑风暴 → 制定计划 → 执行计划"的完整工作流。适合复杂多文件任务，简单任务直接用原生 Claude Code 更快 |
| **`episodic-memory`** | 跨会话记忆：自动存储对话到本地向量数据库（SQLite + Chroma），新会话自动召回相关上下文。告别"每次重开都要交代背景"的痛点。⚠️ 不能替代 CLAUDE.md，稳定的架构决策和项目约定仍应写入 CLAUDE.md |
| **`double-shot-latte`** | 自动续接：任务未完成但上下文快满时自动触发 continue，无需手动干预，长任务场景体验大幅提升 |

> 💡 **安装建议**：以上三个建议所有人安装。`superpowers` 适合复杂多文件任务（简单修 bug 不要走完整流程，会被拖慢），`episodic-memory` 让 Claude Code 拥有跨会话"记忆"，`double-shot-latte` 避免长任务被截断打断。

---

## 🏆 按角色推荐

### 🏗️ Java 系统架构师

| 插件                       | 为什么适合                                                                     |
| -------------------------- | ------------------------------------------------------------------------------ |
| **`jdtls-lsp`**            | Java 代码智能（跳转定义、重构、诊断），架构师看代码必备                         |
| **`kotlin-lsp`**           | Kotlin 是 JVM 生态主力，架构师绕不开                                           |
| **`code-review`**          | 把关团队 PR 质量，多 Agent 并行审查 + 置信度过滤，减少人工 review 负担         |
| **`pr-review-toolkit`**    | 6 个专项审查 Agent，深入审查注释准确性、测试覆盖、错误处理、类型设计           |
| **`security-guidance`**    | 三层安全防御（模式警告 + LLM diff 审查 + 跨文件数据流追踪），架构师对安全负责  |
| **`code-modernization`**   | 遗留 Java 系统现代化改造流水线（评估 → 规则提取 → 架构重设 → 转换 → 加固）     |
| **`feature-dev`**          | 结构化 7 阶段功能开发，在做架构决策前充分理解代码库                             |
| **`terraform`** (external) | 基础设施即代码，架构师管理云资源                                                |
| **`greptile`** (external)  | AI 代码审查平台，可与 CI 流水线集成                                             |
| **`serena`** (external)    | 代码语义理解 Agent，理解大型代码库的利器                                        |
| **`ralph-loop`**           | 迭代式 AI 开发法，复杂架构任务让 Claude 持续改进直到完成                        |

```bash
# Java 架构师批量安装
/plugin install jdtls-lsp@claude-plugins-official
/plugin install kotlin-lsp@claude-plugins-official
/plugin install code-review@claude-plugins-official
/plugin install pr-review-toolkit@claude-plugins-official
/plugin install security-guidance@claude-plugins-official
/plugin install code-modernization@claude-plugins-official
/plugin install feature-dev@claude-plugins-official
/plugin install ralph-loop@claude-plugins-official
```

### 🤖 AI Agent / RAG 应用开发者

| 插件                     | 为什么适合                                                                           |
| ------------------------ | ------------------------------------------------------------------------------------ |
| **`agent-sdk-dev`**      | Agent SDK 脚手架 + 最佳实践验证，Python/TypeScript 双语支持，自动装最新 SDK          |
| **`mcp-server-dev`**     | MCP Server 开发三件套：`build-mcp-server`（工具设计）、`build-mcp-app`（UI 组件）、`build-mcpb`（打包分发） |
| **`mcp-tunnels`**        | 本地 RAG 服务安全暴露给 Claude，无需开放入站端口                                      |
| **`plugin-dev`**         | 把 Agent 能力封装成可复用的 Claude Code 插件，分发给团队                             |
| **`skill-creator`**      | 把 Prompt 工程经验封装成可复用 Skill，支持基准测试和触发优化                         |
| **`context7`** (external)| 实时文档查询，开发 RAG 应用时快速查阅框架/库 API 文档                                |
| **`playground`**         | 创建交互式 HTML 原型，给客户/团队演示 AI 功能的参数空间和效果                        |
| **`firebase`** (external)| 如果 RAG 应用部署在 Firebase                                                         |
| **`serena`** (external)  | 代码语义理解，帮助 Agent 更好地理解项目结构和数据流                                  |
| **`pyright-lsp`**        | Python 是 AI 开发主力语言，静态类型检查减少运行时错误                                 |

```bash
# AI Agent/RAG 开发者批量安装
/plugin install agent-sdk-dev@claude-plugins-official
/plugin install mcp-server-dev@claude-plugins-official
/plugin install mcp-tunnels@claude-plugins-official
/plugin install plugin-dev@claude-plugins-official
/plugin install skill-creator@claude-plugins-official
/plugin install pyright-lsp@claude-plugins-official
/plugin install playground@claude-plugins-official
```

### 🎨 前后端全栈开发

| 插件                          | 为什么适合                                                                     |
| ----------------------------- | ------------------------------------------------------------------------------ |
| **`typescript-lsp`**          | 前端（React/Vue/Next.js）+ Node.js 后端的代码智能                               |
| **`pyright-lsp`**             | Python 后端（FastAPI/Django）+ AI 应用的静态类型检查                            |
| **`gopls-lsp`**               | Go 后端服务，微服务/云原生常见技术栈                                            |
| **`rust-analyzer-lsp`**       | Rust 写高性能后端或 WASM                                                       |
| **`ruby-lsp`**                | Ruby/Rails 后端                                                                |
| **`php-lsp`**                 | PHP/Laravel 后端                                                               |
| **`frontend-design`**         | 生成有辨识度的生产级前端界面，避免千篇一律的 AI 风格                            |
| **`commit-commands`**         | `/commit` `/push` `/pr` 一键 Git 工作流，全栈开发节奏快，减少上下文切换        |
| **`code-simplifier`**         | 前端代码容易冗余，专注简化、复用和效率优化，自动应用修复                        |
| **`code-review`**             | 自动化 PR 审查，保证前后端代码质量一致                                          |
| **`pr-review-toolkit`**       | 6 个专项审查 Agent（注释准确性、测试覆盖、错误处理、类型设计、代码质量、简化）  |
| **`playwright`** (external)   | 浏览器端到端测试，全栈应用的自动化回归利器                                      |
| **`github`** / **`gitlab`** (external) | 代码托管平台深度集成                                                   |
| **`firebase`** (external)     | 如果全栈应用使用 Firebase                                                      |
| **`laravel-boost`** (external)| Laravel 框架加速                                                               |
| **`linear`** (external)       | 项目管理集成（如果团队用 Linear）                                               |
| **`context7`** (external)     | 写代码时实时查文档，不用切浏览器查 API                                          |

```bash
# 全栈开发批量安装
/plugin install typescript-lsp@claude-plugins-official
/plugin install pyright-lsp@claude-plugins-official
/plugin install gopls-lsp@claude-plugins-official
/plugin install frontend-design@claude-plugins-official
/plugin install commit-commands@claude-plugins-official
/plugin install code-simplifier@claude-plugins-official
/plugin install code-review@claude-plugins-official
/plugin install pr-review-toolkit@claude-plugins-official
```

### ⚙️ 跨角色通用

| 插件                             | 为什么适合                                                                     |
| -------------------------------- | ------------------------------------------------------------------------------ |
| **`claude-code-setup`**          | 扫描项目，推荐 MCP Server / Skills / Hooks / Subagents，每个新项目开局用一次   |
| **`claude-md-management`**       | CLAUDE.md 审计 + 维护 + 会话学习，让 Claude 持续记住架构决策和项目约定         |
| **`hookify`**                    | 用 Markdown 创建自定义 Hooks，如阻止提交敏感文件、自动格式化，不用手写 JSON    |
| **`explanatory-output-style`**   | Claude 解释实现选择和代码库模式，学习新技术或接手遗留代码时很有用               |
| **`learning-output-style`**      | 学习模式——Claude 在关键决策点引导你手写代码，合并了 explanatory 功能            |
| **`session-report`**             | 会话摘要报告，回顾每次会话完成了什么，方便复盘                                  |

```bash
# 跨角色通用批量安装
/plugin install claude-code-setup@claude-plugins-official
/plugin install claude-md-management@claude-plugins-official
/plugin install hookify@claude-plugins-official
/plugin install skill-creator@claude-plugins-official
/plugin install explanatory-output-style@claude-plugins-official
/plugin install learning-output-style@claude-plugins-official
/plugin install session-report@claude-plugins-official
```



---

## 🎯 综合角色精选推荐（5 核心 + 3 补充）

> 适用于同时承担 **Java 系统架构 + 前后端全栈 + AI Agent/RAG 开发** 的综合角色。按 5-8 个插件的精简原则，在能力覆盖与上下文开销之间取得最佳平衡。

### 核心 5 个（必须安装）

| 插件 | 覆盖角色 | 为什么必装 |
|------|---------|-----------|
| **`jdtls-lsp`** | 🏗️ 架构师 | Java 代码智能（跳转定义、重构、诊断），架构师看代码的"眼睛" |
| **`typescript-lsp`** | 🎨 全栈 | 前端（React/Vue/Next.js）+ Node.js 后端的代码智能 |
| **`pyright-lsp`** | 🤖 AI + 🎨 全栈 | Python 是 AI 开发主力语言，同时也是后端（FastAPI/Django）常用语言，一门语言覆盖两个角色 |
| **`code-review`** | 🏗️ 架构师 + 🎨 全栈 | 多 Agent 并行审查 PR，架构合规 + 代码质量一步到位，减少人工 review 负担 |
| **`superpowers`** | 全部 | 20+ skills 覆盖 TDD/调试/审查/协作，`/brainstorm → /write-plan → /execute-plan` 完整工作流，三个角色都受益 |

### 补充 3 个（强烈建议）

| 插件 | 覆盖角色 | 为什么建议 |
|------|---------|-----------|
| **`security-guidance`** | 🏗️ 架构师 | 三层安全防御（模式警告 + diff 审查 + 跨文件数据流追踪），架构师对系统安全负最终责任 |
| **`episodic-memory`** | 全部 | 跨会话记忆，三个角色频繁切换时保持项目上下文，不用每次重开都重复交代背景 |
| **`agent-sdk-dev`** | 🤖 AI | Agent SDK 脚手架 + 最佳实践验证，Python/TypeScript 双语支持，AI Agent 开发提效利器 |

```bash
# 核心 5 个（必须安装）
/plugin install jdtls-lsp@claude-plugins-official
/plugin install typescript-lsp@claude-plugins-official
/plugin install pyright-lsp@claude-plugins-official
/plugin install code-review@claude-plugins-official
/plugin install superpowers@claude-plugins-official

# 补充 3 个（强烈建议）
/plugin install security-guidance@claude-plugins-official
/plugin install episodic-memory@claude-plugins-official
/plugin install agent-sdk-dev@claude-plugins-official
```

> ⚠️ **数量原则**：8 个是比较理想的平衡点。装更多不会显著提升能力，反而增加上下文开销和 Hook 延迟。装上后用一周，确认都发挥了作用再考虑增减。

---

## 四、插件使用示例

### code-review — 自动 PR 审查

```bash
# 审查一个 PR（默认从当前分支推导 PR）
/code-review

# 审查指定 PR
/code-review https://github.com/owner/repo/pull/123
```

执行流程：① 检查 PR 是否需要审查（跳过已关闭、draft、已审查的）→ ② 收集 CLAUDE.md 准则 → ③ 总结 PR 变更 → ④ 4 个并行 Agent 分别审查合规性、正确性、安全性、可维护性 → ⑤ 基于置信度评分过滤误报 → ⑥ 发布高质量审查意见

### commit-commands — 一键 Git 工作流

```bash
# 自动生成 commit message 并提交
/commit

# 推送到远程
/push

# 创建 PR（自动生成 title 和 description）
/pr
```

`/commit` 会分析暂存和未暂存的变更，参考仓库最近的 commit message 风格，自动生成匹配的提交信息。

### security-guidance — 三层安全审查

安装后自动生效，无需手动触发：

- **第 1 层**：Edit/Write 时正则检查 ~25 种危险模式（`yaml.load`、`pickle.load`、`innerHTML`、硬编码密钥等）
- **第 2 层**：每次 Claude 完成输出后，将 diff 发送给 Opus 做快速安全审查，高危发现反馈给 Claude 自动修复
- **第 3 层**：`git commit` 时启动 SDK Agent，跨文件追踪数据流，发现模式匹配遗漏的深层漏洞（IDOR、认证绕过、跨文件 SSRF）

### feature-dev — 结构化功能开发

```bash
# 启动 7 阶段功能开发流程
/feature-dev "为订单系统添加退款功能"
```

7 个阶段：理解代码库 → 澄清需求 → 探索已有实现 → 架构设计 → 实现 → 测试 → 质量审查。每个阶段通过后才进入下一阶段。

### claude-code-setup — 项目自动化推荐

```bash
# 分析当前项目，推荐自动化配置
"帮我推荐这个项目的自动化和 hooks 配置"
```

扫描代码库后，推荐 4 类自动化：
- **MCP Servers**：如 context7 查文档、Playwright 前端测试
- **Skills**：如 frontend-design、Plan agent
- **Hooks**：如自动格式化、自动 lint、阻止提交敏感文件
- **Subagents**：如安全审查、性能审查、可访问性审查

### hookify — 轻松创建 Hooks

```bash
# 从对话分析中创建 hook
/hookify

# 或者直接描述想要的 hook
/hookify "每次 Claude 生成 Python 代码时，检查是否使用了安全的依赖"
```

创建的 hook 以 Markdown + YAML frontmatter 存储，支持正则匹配，无需手动编辑 `hooks.json`。

---

### 综合角色 8 插件使用指南

> 以下为 **Java 架构师 × AI 全栈** 综合角色已安装的 8 个插件的具体使用方式。

### LSP 系列 — 代码智能（jdtls-lsp / typescript-lsp / pyright-lsp）

三个语言服务器安装后**自动生效，无需手动触发**。在 Claude Code 中编写对应语言代码时自动提供：

- **智能补全**：输入时自动提示方法名、变量、导入路径
- **跳转定义**：`Go to Definition` 跳转到类/方法的定义位置
- **错误诊断**：语法错误、类型不匹配实时红色波浪线提示
- **悬停文档**：鼠标悬停显示方法签名、参数说明、Javadoc/JSDoc

```bash
# 安装后自动激活，无需额外配置
# 验证是否生效：打开对应语言的代码文件，观察是否有语法高亮和错误提示
/plugin install jdtls-lsp@claude-plugins-official       # Java — Eclipse JDT.LS
/plugin install typescript-lsp@claude-plugins-official   # TypeScript / JavaScript / TSX
/plugin install pyright-lsp@claude-plugins-official      # Python — 静态类型检查
```

| 语言 | 插件 | 主要能力 |
|------|------|---------|
| Java | `jdtls-lsp` | 跳转定义、重构（重命名/提取方法）、Maven/Gradle 项目识别 |
| TypeScript / JS | `typescript-lsp` | React/Vue/Next.js JSX 支持、Node.js 类型推断 |
| Python | `pyright-lsp` | 类型检查、AI 库补全（PyTorch/LangChain 等） |

### superpowers — 结构化工作流

提供 3 个核心斜杠命令，形成"思考 → 设计 → 执行"的完整开发闭环：

```bash
# 1. 头脑风暴 — 讨论方案、澄清需求、探索多种实现思路
/brainstorm "为订单系统添加退款功能，需要考虑哪些场景？"

# 2. 制定计划 — 将讨论结果转化为可执行的步骤清单
/write-plan

# 3. 执行计划 — 按计划逐步实现，每步完成后进入下一步
/execute-plan
```

**典型使用流程**：
```
你: /brainstorm "用户认证增加 SSO 企业单点登录，支持 Azure AD 和 Okta"
Claude: [分析 3 种方案，推荐 SAML 2.0 集成，列出影响模块和风险点]

你: /write-plan
Claude: [生成 12 步执行计划，含数据库迁移、配置变更、测试覆盖]

你: /execute-plan
Claude: [依次执行每步，完成后自动进入下一步，遇到问题暂停讨论]
```

> ⚠️ **小任务不要走完整流程**：修个 typo 或加一行日志直接用原生 Claude Code，走 `/brainstorm → /write-plan → /execute-plan` 反而耗时。

### code-review — PR 审查

```bash
# 审查当前分支对应的 PR
/code-review

# 审查指定 PR
/code-review https://github.com/owner/repo/pull/123
```

执行流程：检查 PR 状态 → 收集 CLAUDE.md 准则 → 总结变更 → 4 个并行 Agent 分别审查（合规性、正确性、安全性、可维护性）→ 置信度过滤误报 → 发布审查意见。

### security-guidance — 安全审查

安装后**全程自动生效**，无需手动触发：

| 层级 | 触发时机 | 检查内容 |
|------|---------|---------|
| 第 1 层 | Edit / Write 时 | 正则检查 ~25 种危险模式（`yaml.load`、`innerHTML`、硬编码密钥、SQL 拼接等） |
| 第 2 层 | Claude 输出完成后 | LLM 对本次变更 diff 做快速安全审查，高危发现自动反馈给 Claude 修复 |
| 第 3 层 | `git commit` 时 | SDK Agent 跨文件追踪数据流，发现深层漏洞（IDOR、认证绕过、跨文件 SSRF） |

### agent-sdk-dev — Agent SDK 项目脚手架

```bash
# 创建新的 Claude Agent SDK 项目（自动安装最新 SDK、生成项目结构）
/new-sdk-app
```

创建后自动得到：项目骨架、最佳实践配置、示例代码，可直接在此基础上开发 AI Agent 应用。支持 Python 和 TypeScript。

### frontend-design — 前端界面生成

无需手动触发，当向 Claude 描述前端需求时，Skill 自动激活。会在标准 AI 风格基础上注入有辨识度的设计：

```bash
# 直接描述需求，插件自动激活
"帮我做一个订单管理后台的仪表盘页面，包含数据概览卡片、最近订单表格和收入趋势图"

# Claude 会生成带有精心配色、排版、动效的界面，而不是千篇一律的灰色卡片 + 蓝按钮
```

> 你越不擅长前端，这个插件的价值越大——它弥补了你自己做不好的设计和审美部分。

---

## 五、角色 × 插件 对照总表

| 插件                             | 🏗️ 架构师 | 🤖 AI/Agent | 🎨 全栈 | 分类           |
| -------------------------------- | :-------: | :---------: | :-----: | -------------- |
| **`jdtls-lsp`**                  |    ✅     |             |         | LSP            |
| **`kotlin-lsp`**                 |    ✅     |             |         | LSP            |
| **`typescript-lsp`**             |           |             |    ✅   | LSP            |
| **`pyright-lsp`**                |           |      ✅     |    ✅   | LSP            |
| **`gopls-lsp`**                  |           |             |    ✅   | LSP            |
| **`rust-analyzer-lsp`**          |           |             |    ✅   | LSP            |
| **`ruby-lsp`**                   |           |             |    ✅   | LSP            |
| **`php-lsp`**                    |           |             |    ✅   | LSP            |
| **`code-review`**                |    ✅     |             |    ✅   | 代码审查       |
| **`pr-review-toolkit`**          |    ✅     |             |    ✅   | 代码审查       |
| **`security-guidance`**          |    ✅     |             |    ✅   | 代码审查       |
| **`code-simplifier`**            |           |             |    ✅   | 代码审查       |
| **`feature-dev`**                |    ✅     |             |         | 开发工作流     |
| **`commit-commands`**            |           |             |    ✅   | 开发工作流     |
| **`code-modernization`**         |    ✅     |             |         | 开发工作流     |
| **`ralph-loop`**                 |    ✅     |             |         | 开发工作流     |
| **`agent-sdk-dev`**              |           |      ✅     |         | SDK/插件开发   |
| **`mcp-server-dev`**             |           |      ✅     |         | SDK/插件开发   |
| **`mcp-tunnels`**                |           |      ✅     |         | SDK/插件开发   |
| **`plugin-dev`**                 |           |      ✅     |         | SDK/插件开发   |
| **`frontend-design`**            |           |             |    ✅   | 前端开发       |
| **`playground`**                 |           |      ✅     |         | 前端开发       |
| **`playwright`** (external)      |           |             |    ✅   | 外部集成       |
| **`github`/`gitlab`** (external) |           |             |    ✅   | 外部集成       |
| **`terraform`** (external)       |    ✅     |             |         | 外部集成       |
| **`greptile`** (external)        |    ✅     |             |         | 外部集成       |
| **`serena`** (external)          |    ✅     |      ✅     |         | 外部集成       |
| **`context7`** (external)        |           |      ✅     |    ✅   | 外部集成       |
| **`firebase`** (external)        |           |      ✅     |    ✅   | 外部集成       |
| **`laravel-boost`** (external)   |           |             |    ✅   | 外部集成       |
| **`linear`** (external)          |           |             |    ✅   | 外部集成       |
| **`claude-code-setup`**          |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`claude-md-management`**       |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`hookify`**                    |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`skill-creator`**              |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`explanatory-output-style`**   |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`learning-output-style`**      |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`session-report`**             |    ✅     |      ✅     |    ✅   | 配置与辅助     |
| **`superpowers`**                |    ✅     |      ✅     |    ✅   | 开发增强       |
| **`episodic-memory`**            |    ✅     |      ✅     |    ✅   | 开发增强       |
| **`double-shot-latte`**          |    ✅     |      ✅     |    ✅   | 开发增强       |




# 开发实践：在开发实践中，展示插件使用效果：

## 系统一：
```
帮我用django创建一个todo项目，要求实现功能：
1.默认显示当天的todo，可以对todo进行增删改查。
2.创建todo时，可以设置名称、详细内容、优先级、完成时间。
3.可以按照日期查看之前的todo
4.界面用frontend-design设计
5.数据库用sqlite
6.Python环境用uv
7.前端界面用普通的html+css+js+tailwindcss
```

## 系统二：
```
帮我使用springboot创建一个会议室预定项目，主要解决公司各个部门线下预定会议室冲突问题。
1.当前公司只有一间会议室，同一个时间段只能有一个部门预定同一个会议室（后面可能会有多间会议室）
2.界面用frontend-design设计
3.数据库用sqlite
```