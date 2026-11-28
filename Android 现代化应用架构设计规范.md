Android 现代化应用架构设计规范

架构方案：Feature-based Modular Architecture + MVVM + UDF + Clean Architecture

---

一、架构总体目标

本项目采用模块化、分层化、单向数据流的架构设计，确保应用具备良好的可维护性、可扩展性、可测试性和模块独立性。

核心设计原则：

1. 高内聚、低耦合。
2. 功能模块独立管理。
3. UI 状态统一管理。
4. 数据流保持单向。
5. 业务逻辑与 UI 分离。
6. 数据访问统一管理。
7. 全局功能统一协调。
8. 模块之间通过明确的接口通信。
9. 依赖方向清晰，避免循环依赖。
10. 支持后续功能扩展和独立测试。

整体架构需要保证每个功能模块拥有明确的职责边界，同时通过统一的应用级协调机制处理跨功能交互。

在 UI 层采用统一的状态管理规范，在业务层采用独立的业务逻辑组织方式，在数据层采用统一的数据访问机制。

通过这些设计，使应用在功能数量增加、业务复杂度提升以及后期维护时，仍然能够保持清晰的架构关系。

二、核心架构组成

整体采用以下架构组合：

1. Feature-based Modular Architecture

按功能划分独立模块。

每个 Feature 负责自己的功能、界面、状态和业务交互。

例如：

- Home Feature
- Profile Feature
- Settings Feature
- Message Feature
- History Feature

每个 Feature 尽量保持独立，避免直接依赖其他 Feature 的内部实现。

Feature 之间通过明确的接口、共享业务数据源或应用级协调机制进行交互。

每个 Feature 应当拥有自己的 UI 状态管理机制、用户事件处理机制以及业务操作入口。

不同 Feature 可以使用相同的架构规范，但不要求每个 Feature 内部都具有相同的复杂程度。

2. MVVM（Model-View-ViewModel）

负责 UI 与业务逻辑之间的职责分离。

View：

- 负责 UI 展示。
- 负责接收用户交互。
- 将用户操作转换为 UiEvent。
- 根据 UiState 更新界面。
- 不直接承担复杂业务逻辑。

ViewModel：

- 负责 UI 状态管理。
- 负责事件处理。
- 负责业务操作协调。
- 负责调用 UseCase。
- 根据业务执行结果更新 UiState。
- 根据需要发送 UiEffect。

Model：

- 负责业务数据及相关数据模型。
- 表示和组织业务所需的数据。
- 配合 Domain 和 Data 层完成数据访问及转换。

View 不直接承担复杂业务逻辑，ViewModel 不直接依赖具体网络或数据库实现。

3. UDF（Unidirectional Data Flow）

采用单向数据流管理 UI 交互。

基本流程：

View → UiEvent → ViewModel → UiState → View

具体规则：

- View 负责发送用户事件。
- ViewModel 负责处理事件。
- ViewModel 协调业务操作。
- ViewModel 更新 UI State。
- View 根据最新 State 渲染界面。
- 一次性 UI 操作通过 UiEffect 处理。

UDF 的核心目的是保证 UI 状态具有明确的数据来源和更新方向。

避免多个组件直接修改同一个 UI 状态，减少状态混乱和数据不一致的问题。

4. Reducer

用于复杂 UI 状态的集中式转换。

核心职责：

- 接收当前 State。
- 接收 UiEvent。
- 根据事件计算新的 State。
- 保证状态转换具有确定性。
- 便于单元测试。
- 减少分散的状态修改逻辑。

基本形式：

"reduce(currentState, event) → newState"

Reducer 不是所有功能的强制要求。

简单功能可以直接在 ViewModel 中更新 State。

对于状态较多、交互复杂、存在多个状态转换分支的页面，建议使用 Reducer 统一管理状态变化。

Reducer 应尽量保持纯函数特性，不直接执行网络请求、数据库操作、导航等副作用。

异步业务操作由 ViewModel 协调，业务执行完成后再根据执行结果更新状态。

5. Clean Architecture

采用分层架构，将 UI、业务规则和数据访问分离。

主要分为：

- Presentation Layer
- Domain Layer
- Data Layer

各层通过明确的接口进行交互，核心业务逻辑不依赖具体 UI 框架和数据源实现。

Presentation Layer：

负责界面展示、用户交互、UI 状态管理以及业务操作协调。

Domain Layer：

负责核心业务规则、业务模型、UseCase 和 Repository 接口定义。

Data Layer：

负责具体数据获取、数据存储、Repository 实现和数据转换。

核心业务逻辑应保持独立，避免直接依赖网络框架、数据库框架或 UI 框架。

6. Repository Pattern

统一数据访问入口。

负责：

- 网络数据获取。
- 本地数据库访问。
- 数据缓存。
- 多数据源协调。
- 数据转换和统一返回。
- 数据持久化。
- 根据业务需求处理远程与本地数据同步。

Repository Interface 通常定义在 Domain 层，具体实现放在 Data 层。

ViewModel 通过 UseCase 或 Repository 接口获取业务数据，不直接访问具体网络或数据库实现。

Repository 负责屏蔽底层数据源的实现细节，为上层提供统一的数据访问能力。

7. UseCase

封装独立的业务操作。

例如：

- LoginUseCase
- GetProfileUseCase
- UpdateSettingsUseCase
- GetHistoryUseCase

ViewModel 通过 UseCase 调用业务逻辑，不直接承担复杂业务规则。

UseCase 主要负责：

- 封装独立业务操作。
- 组合多个 Repository 操作。
- 执行业务规则和数据校验。
- 处理具有明确业务含义的操作流程。
- 为 ViewModel 提供清晰的业务调用入口。

简单业务不必强制创建 UseCase，避免过度抽象。

对于需要被多个功能复用、包含多个业务步骤或具有独立业务含义的操作，建议使用 UseCase。

三、整体架构分层

1. App Layer

负责整个应用的统一入口和全局协调。

主要组成：

- Application Entry
- MainActivity
- AppCoordinator
- AppViewModel
- AppNavigation
- GlobalState
- Feature Assembly

职责：

- 应用初始化。
- 全局导航管理。
- 全局状态管理。
- Feature 组装。
- 跨 Feature 流程协调。
- 应用级生命周期管理。

App 层不负责所有 Feature 的具体业务逻辑。

AppViewModel 只管理应用级别的状态，不应该成为所有 Feature 的状态容器。

AppCoordinator 负责跨功能流程协调，不应该替代各个 Feature 自己的 ViewModel。

2. Feature Layer

负责独立功能的实现。

每个 Feature 内部采用以下架构组织方式：

Feature
│
├── MVVM
│   ├── View
│   ├── ViewModel
│   └── Model
│
├── UDF
│   ├── UiState
│   ├── UiEvent
│   └── UiEffect
│
├── Reducer（按需使用）
│   ├── Current State
│   ├── State Transition
│   └── New State
│
└── Feature Navigation

MVVM：

负责界面展示与业务逻辑协调的职责划分。

UDF：

负责统一 UI 数据流转方向，通过 UiEvent、UiState 和 UiEffect 管理界面交互。

Reducer：

负责复杂 UI 状态的集中式转换。

主要组成：

- Screen
- ViewModel
- UiState
- UiEvent
- UiEffect
- Reducer（按需使用）
- Feature Navigation

职责：

- UI 展示。
- 用户交互。
- 功能内部状态管理。
- 业务操作协调。
- 功能内部导航。
- UI 副作用处理。

每个 Feature 独立管理自己的状态，不将所有功能状态集中到一个全局 ViewModel。

Feature 可以调用 Domain 层提供的 UseCase 和 Repository 接口，但不应该直接访问其他 Feature 的内部 ViewModel 或内部实现。

3. Domain Layer

负责核心业务逻辑。

主要组成：

- Domain Model
- UseCase
- Repository Interface
- Business Rules

职责：

- 定义业务规则。
- 封装业务操作。
- 定义数据访问接口。
- 保持业务逻辑独立。

Domain 层不依赖具体 UI 实现，也不依赖具体网络和数据库实现。

4. Data Layer

负责具体数据实现。

主要组成：

- Repository Implementation
- Remote DataSource
- Local DataSource
- DTO
- Entity
- Mapper

职责：

- 网络请求。
- 本地数据存储。
- 数据缓存。
- 数据转换。
- 数据源协调。

Data 层实现 Domain 层定义的 Repository Interface，负责将外部数据模型转换为业务层使用的 Domain Model。

5. Core Layer

提供全项目共享的基础设施。

主要组成：

- Core Common
- Core Network
- Core Database
- Core DataStore
- Core Design System
- Core Logger
- Core Testing

职责：

- 公共工具。
- 网络基础配置。
- 数据库基础配置。
- 公共 UI 组件。
- 日志管理。
- 测试辅助工具。

Core 层主要提供通用基础设施，不应该承载具体 Feature 的业务逻辑。

四、整体架构逻辑关系与数据流

本章节用于说明整个 Android 应用的架构组成、各个架构之间的关系，以及不同层级之间的数据流转方式。

以下结构均为架构逻辑示意图，不代表实际项目文件夹、代码文件或 Gradle Module 的物理结构。

1. 整体架构关系

Application
│
├── App Layer
│   ├── Application Entry
│   ├── AppCoordinator
│   ├── AppViewModel
│   ├── AppNavigation
│   ├── GlobalState
│   └── Feature Assembly
│
├── Feature Layer
│   │
│   ├── Home Feature
│   │   ├── MVVM
│   │   ├── UDF
│   │   └── Reducer（按需）
│   │
│   ├── Profile Feature
│   │   ├── MVVM
│   │   ├── UDF
│   │   └── Reducer（按需）
│   │
│   ├── Settings Feature
│   │   ├── MVVM
│   │   ├── UDF
│   │   └── Reducer（按需）
│   │
│   ├── Message Feature
│   │   ├── MVVM
│   │   ├── UDF
│   │   └── Reducer（按需）
│   │
│   └── History Feature
│       ├── MVVM
│       ├── UDF
│       └── Reducer（按需）
│
├── Domain Layer
│   ├── Domain Model
│   ├── UseCase
│   ├── Repository Interface
│   └── Business Rules
│
├── Data Layer
│   ├── Repository Implementation
│   ├── Remote DataSource
│   ├── Local DataSource
│   ├── DTO / Entity
│   └── Mapper
│
└── Core Layer
    ├── Core Common
    ├── Core Network
    ├── Core Database
    ├── Core DataStore
    ├── Core Design System
    ├── Core Logger
    └── Core Testing

整体架构由 App、Feature、Domain、Data 和 Core 几个主要部分组成。

其中：

- App Layer 负责应用级管理与协调。
- Feature Layer 负责具体功能实现。
- Domain Layer 负责业务规则与业务操作。
- Data Layer 负责数据获取和存储。
- Core Layer 提供全局共享的基础设施。

2. Feature 内部架构关系

每个 Feature 使用统一的架构组织规范。

Feature
│
├── MVVM
│   │
│   ├── View
│   │   ├── Screen
│   │   ├── UI Rendering
│   │   └── User Interaction
│   │
│   ├── ViewModel
│   │   ├── Event Handling
│   │   ├── State Management
│   │   └── Business Coordination
│   │
│   └── Model
│       └── UI / Domain Data
│
├── UDF
│   │
│   ├── UiState
│   ├── UiEvent
│   └── UiEffect
│
├── Reducer（按需使用）
│   │
│   ├── Current State
│   ├── State Transition
│   └── New State
│
└── Feature Navigation

其中 MVVM、UDF 和 Reducer 是相互配合的关系，而不是相互替代的关系。

- MVVM 确定整体职责划分。
- UDF 规范数据流转方向。
- Reducer 负责集中处理复杂状态转换。

3. Feature 内部完整数据流

              User Interaction
                     │
                     ▼
                    View
                     │
                     ▼
                  UiEvent
                     │
                     ▼
                 ViewModel
                     │
             ┌───────┴────────┐
             │                │
             ▼                ▼
        Reducer（可选）    UseCase
             │                │
             │                ▼
             │            Repository
             │                │
             │                ▼
             │             Data Layer
             │                │
             │                ▼
             │          Remote / Local
             │                │
             │                ▼
             │          Business Result
             │                │
             │                ▼
             │           ViewModel
             │                │
             └────────┬───────┘
                      │
                      ▼
                   UiState
                      │
                      ▼
                     View
                      │
                      ▼
                 UI Re-render

该图表示整体逻辑，Reducer 并非异步业务操作的执行者。

具体执行过程：

1. 用户在 View 中执行操作。
2. View 将操作转换为 UiEvent。
3. ViewModel 接收并处理 UiEvent。
4. 如果需要执行业务操作，ViewModel 调用 UseCase。
5. UseCase 调用 Repository。
6. Repository 通过 Data Layer 获取或保存数据。
7. 业务执行结果返回 ViewModel。
8. ViewModel 根据结果生成状态更新。
9. 如果当前 Feature 使用 Reducer，则通过 Reducer 计算新的 UiState。
10. 如果没有使用 Reducer，则由 ViewModel 直接更新 UiState。
11. View 观察最新 UiState 并重新渲染界面。

UiEffect 作为独立的一次性副作用通道，由 ViewModel 根据需要发送。

例如：

- ShowToast
- Navigate
- ShowDialog
- CopyToClipboard
- RequestPermission

UiEffect 不参与长期 UiState 的保存和渲染。

4. UDF 状态管理数据流

              User Action
                  │
                  ▼
                View
                  │
                  ▼
               UiEvent
                  │
                  ▼
              ViewModel
                  │
          ┌───────┴────────┐
          │                │
          ▼                ▼
     State Update      Side Effect
          │                │
          ▼                ▼
       Reducer          UiEffect
       （可选）             │
          │                ▼
          ▼              View
       UiState          Effect Handling
          │
          ▼
         View
          │
          ▼
      UI Rendering

状态管理规范：

- UiState 表示当前界面的完整状态。
- UiEvent 表示用户或 UI 产生的操作事件。
- UiEffect 表示一次性 UI 副作用。
- Reducer 负责复杂状态转换。
- ViewModel 负责协调事件处理、业务操作和状态更新。

对于简单功能，可以不引入 Reducer，直接通过 ViewModel 管理 State。

对于复杂功能，应尽量集中状态转换逻辑，避免状态更新散落在多个位置。

5. Clean Architecture 分层关系

┌──────────────────────────────────────┐
│           Presentation Layer         │
│                                      │
│  View / ViewModel / UiState          │
│  UiEvent / UiEffect / Reducer        │
└──────────────────┬───────────────────┘
                   │
                   ▼
┌──────────────────────────────────────┐
│              Domain Layer            │
│                                      │
│  Domain Model                        │
│  UseCase                             │
│  Repository Interface                │
│  Business Rules                      │
└──────────────────▲───────────────────┘
                   │
                   │ Implements Interface
                   │
┌──────────────────┴───────────────────┐
│               Data Layer             │
│                                      │
│  Repository Implementation           │
│  Remote DataSource                   │
│  Local DataSource                    │
│  DTO / Entity / Mapper               │
└──────────────────────────────────────┘

依赖原则：

- Presentation Layer 依赖 Domain Layer。
- Data Layer 实现 Domain Layer 定义的接口。
- Domain Layer 不依赖 Presentation Layer。
- Domain Layer 不依赖 Data Layer 的具体实现。
- Core Layer 提供可复用的基础设施能力。

6. Feature 之间的协作关系

                    App Layer
                        │
                        ▼
                 AppCoordinator
                        │
           ┌────────────┼────────────┐
           │            │            │
           ▼            ▼            ▼
       Feature A    Feature B    Feature C
           │            │            │
           └────────────┼────────────┘
                        │
                        ▼
                   Domain Layer
                        │
                ┌───────┴────────┐
                │                │
                ▼                ▼
             UseCase        Repository
                                  ▲
                                  │
                              Data Layer
                                  │
                                  ▼
                              DataSource

Feature 之间不直接持有彼此的 ViewModel。

推荐通过以下方式实现协作：

- 共享业务数据：Repository。
- 业务操作：UseCase。
- 全局状态变化：共享状态数据源。
- 跨 Feature 流程协调：AppCoordinator。
- 页面跳转：Navigation。

AppCoordinator 只负责跨 Feature 的流程协调，不负责接管 Feature 内部的业务实现。

7. App 级别状态管理关系

                 Application
                      │
                      ▼
                 AppViewModel
                      │
                      ▼
                  GlobalState
                      │
          ┌───────────┼───────────┐
          │           │           │
          ▼           ▼           ▼
      Feature A   Feature B   Feature C
          │           │           │
          ▼           ▼           ▼
      Local State Local State Local State

Global State 负责真正属于整个 App 的共享状态。

每个 Feature 根据自己的需要订阅全局状态，并维护自己的局部 UI 状态。

不同 Feature 不应该直接共享或修改彼此的内部 UiState。

---

五、UI 状态管理规范

统一使用以下三种概念：

1. UiState

表示当前 UI 的完整状态。

例如：

- Loading
- Success
- Error
- Empty
- 当前选中项
- 当前输入内容

UiState 推荐使用不可变 Data Class。

通过 StateFlow 对外提供只读状态。

ViewModel 内部负责更新状态，对外暴露只读状态，避免 View 直接修改状态。

UiState 应尽可能描述当前界面渲染所需要的数据。

2. UiEvent

表示用户或 UI 产生的操作事件。

例如：

- ButtonClicked
- Refresh
- ItemSelected
- InputChanged
- ConfirmClicked

建议使用 Sealed Interface 统一管理。

UiEvent 应明确表达用户意图或 UI 操作。

View 接收用户操作后，将对应事件发送给 ViewModel，由 ViewModel 统一处理。

3. UiEffect

表示一次性 UI 副作用。

例如：

- ShowToast
- Navigate
- ShowDialog
- CopyToClipboard
- RequestPermission

UiEffect 不应被当作长期 UI 状态使用。

对于只需要执行一次的操作，应通过独立的 Effect 通道发送，避免页面重新订阅或配置变化时重复执行。

4. Reducer

负责处理复杂状态转换。

推荐数据流：

UiEvent → Reducer → New UiState → View

对于需要异步操作的事件，由 ViewModel 协调 UseCase，并将加载成功或失败结果转换为状态更新事件，再交给 Reducer 更新 State。

Reducer 只负责状态转换，不负责执行异步业务操作。

例如：

1. 用户触发 Refresh。
2. ViewModel 接收 Refresh 事件。
3. ViewModel 调用对应 UseCase。
4. ViewModel 根据执行结果生成状态更新事件。
5. Reducer 根据当前 State 和状态更新事件生成新的 State。
6. View 根据最新 State 更新界面。

这样可以将业务执行和状态转换分开管理，使状态更新更加清晰，也更容易进行单元测试。

六、全局状态与 Feature 状态

1. Global State

用于管理真正属于整个 App 的状态。

例如：

- 用户登录状态。
- 全局主题。
- 全局配置。
- 全局网络状态。

Global State 应由应用级别的状态管理机制统一维护。

不同 Feature 可以订阅自己需要的全局状态，但不应该随意修改其他 Feature 的内部状态。

对于跨页面共享的业务数据，优先使用 Repository 或共享业务状态数据源，不应简单地把所有业务数据都放入 Global State。

2. Feature State

每个 Feature 独立管理自己的 UI 状态。

例如：

- 页面加载状态。
- 当前列表数据。
- 当前选中项。
- 页面展开或收起状态。
- 功能内部交互状态。

基本原则：

全局状态由 App 级别管理，局部状态由对应 Feature 管理。

禁止将所有 Feature 的 UiState 集中到一个 AppUiState 中。

Feature 内部状态应由对应 Feature 的 ViewModel 维护，避免不同 Feature 之间出现不必要的状态耦合。

七、Feature 之间的通信规范

Feature 之间不建议直接持有彼此的 ViewModel。

推荐以下通信方式：

共享业务数据： 通过 Repository。

业务操作： 通过 UseCase。

全局状态变化： 通过共享状态数据源。

跨功能流程协调： 通过 AppCoordinator。

页面跳转： 通过 Navigation 接口。

一次性跨模块通知： 根据需要采用明确的事件接口。

避免 Feature 之间形成双向依赖。

如果多个 Feature 需要访问相同的业务数据，应考虑将其归属到统一的 Domain 和 Repository 中，而不是让一个 Feature 直接访问另一个 Feature 的内部实现。

Feature 之间应通过稳定的接口通信，避免直接依赖具体实现。

八、App Coordinator

负责跨 Feature 的流程协调。

主要职责：

- 协调多个 Feature 的业务流程。
- 处理跨功能操作。
- 管理应用级流程。
- 根据全局状态协调功能行为。

不负责：

- 替代所有 ViewModel。
- 管理所有 Feature 的 UI State。
- 承担所有业务规则。
- 直接操作所有页面的内部实现。

优先使用 Repository 和 UseCase 处理共享业务，只有确实需要跨 Feature 流程协调时才引入 Coordinator。

AppCoordinator 应保持职责单一，避免随着项目扩展逐渐演变为万能控制器。

九、Navigation Architecture

统一管理应用导航。

建议划分：

App Navigation：

管理应用顶层导航，例如主页面切换、应用级路由和跨 Feature 导航。

Feature Navigation：

管理功能内部导航，例如同一个功能内部的页面跳转。

导航参数应尽可能使用简单、可序列化的数据标识，避免在路由之间直接传递复杂业务对象。

页面导航与业务逻辑保持分离。

Feature 应通过明确的导航接口暴露必要的导航能力，避免 App 层直接依赖 Feature 的内部页面实现。

导航设计还应考虑：

- 页面返回行为。
- 深层链接。
- 页面参数恢复。
- 配置变化后的状态恢复。
- 登录状态与导航权限之间的关系。

十、Dependency Injection

采用依赖注入管理对象创建和依赖关系。

可以选择 Hilt 或 Koin。

主要管理：

- ViewModel。
- UseCase。
- Repository。
- DataSource。
- Network Client。
- Database。
- 公共服务对象。

通过依赖注入减少模块之间的直接耦合。

依赖关系优先通过构造函数注入，避免大量使用全局 Service Locator 或手动创建依赖对象。

不同依赖应根据生命周期合理管理，例如：

- Application 级别依赖。
- Singleton 依赖。
- Feature 或页面级别依赖。
- ViewModel 生命周期依赖。

依赖注入配置应保持清晰，避免不同模块重复创建相同的基础设施对象。

十一、统一异常处理

建立统一错误模型。

建议区分：

- Network Error
- Authentication Error
- Business Error
- Validation Error
- Database Error
- Unknown Error

Data 层负责将底层异常转换为统一的数据或领域错误。

Domain 层根据业务需要定义和传递业务错误。

Presentation 层根据错误类型决定如何展示。

例如：

- 网络异常可以显示网络错误提示。
- 身份认证异常可以引导用户重新登录。
- 参数校验异常可以显示表单校验信息。
- 业务异常可以显示对应的业务提示。
- 未知异常可以展示通用错误信息，并记录日志。

避免在各个 ViewModel 中重复编写大量异常处理逻辑。

异常处理还应明确任务取消、超时和异常传播规则，避免异常被静默忽略。

十二、Lifecycle Management

统一考虑 Android 各类组件的生命周期。

主要包括：

- Application Lifecycle
- Activity Lifecycle
- Fragment Lifecycle
- Compose Lifecycle
- Service Lifecycle
- Background Task Lifecycle

对于后台任务，应根据实际场景选择 Coroutine、WorkManager 或 Service。

UI 状态订阅应遵循生命周期感知原则。

在 Activity、Fragment 和 Compose 中，应使用符合生命周期要求的状态收集方式，避免页面不可见时仍然执行不必要的 UI 工作。

ViewModel 应负责与页面生命周期相适应的 UI 业务状态管理，不应随意持有 Activity、View 或其他短生命周期对象。

对于需要长期运行或独立于页面存在的任务，应使用适合的后台任务管理机制。

十三、Testing Architecture

建立完整测试体系。

1. Unit Test

测试：

- Reducer。
- UseCase。
- Repository。
- 业务规则。
- Mapper。

重点验证业务逻辑、状态转换和数据转换是否符合预期。

Reducer 应尽量通过输入 State 和 Event 验证输出 State，保证状态转换的确定性。

2. ViewModel Test

测试：

- UiEvent 处理。
- UiState 更新。
- UiEffect 发送。
- 异步业务操作。
- 异常处理。
- 加载状态与成功、失败状态转换。

测试时应使用 Fake 或 Mock 依赖，避免依赖真实网络和数据库环境。

3. UI Test

测试：

- 页面展示。
- 用户交互。
- 页面状态变化。
- 导航行为。
- 不同 UiState 下的界面展示。

重点验证 UI 是否能够根据状态正确渲染，以及用户操作是否能够产生预期事件。

4. Integration Test

测试：

- Repository 与数据源。
- 多模块交互。
- 跨 Feature 流程。
- 数据持久化。
- 网络与本地数据协调。

通过集成测试验证不同架构层和模块之间的协作是否正常。

测试应覆盖核心业务路径和容易出现问题的边界情况，而不是单纯追求测试数量。

十四、架构实施原则

项目实施过程中应遵循以下原则：

1. 优先确定 Feature 边界，明确每个功能的职责范围。
2. 明确模块之间的依赖方向，避免循环依赖。
3. 先建立基础的数据流规范，再逐步完善复杂状态管理。
4. Feature 内部采用 MVVM + UDF 作为基础组织方式。
5. 简单功能不强制使用 Reducer，复杂状态转换再引入 Reducer。
6. 简单业务不强制创建 UseCase，避免过度抽象。
7. 全局状态与局部状态严格区分。
8. 不允许 Feature 之间随意访问内部实现。
9. 不建立万能 ViewModel 或万能 Coordinator。
10. 公共能力放入 Core，业务逻辑放入 Domain。
11. 数据访问统一通过 Repository 管理。
12. 复杂业务流程尽量通过 UseCase 封装。
13. 跨 Feature 流程由 AppCoordinator 按需协调。
14. 根据项目实际规模逐步完善模块边界。
15. 优先保证架构清晰和职责明确，不为了使用架构模式而增加不必要的抽象。

各模块应根据实际业务复杂度选择合适的实现方式，不要求所有模块都具有完全相同的内部复杂度。

十五、最终架构组合

本项目最终采用：

整体架构：

Feature-based Modular Architecture

UI 架构：

MVVM + UDF

Feature 内部组织：

Feature
│
├── MVVM
│   ├── View
│   ├── ViewModel
│   └── Model
│
├── UDF
│   ├── UiState
│   ├── UiEvent
│   └── UiEffect
│
└── Reducer（按需使用）
    ├── State
    ├── Event
    └── State Transition

UI 状态管理：

UiState + UiEvent + UiEffect + Reducer（按需）

业务架构：

Clean Architecture

数据管理：

Repository Pattern + DataSource

业务操作：

UseCase

全局协调：

AppCoordinator + Global State

导航管理：

App Navigation + Feature Navigation

依赖管理：

Dependency Injection

公共基础设施：

Core Module + Design System

质量保障：

Unit Test + ViewModel Test + UI Test + Integration Test

最终目标

建立一套职责清晰、依赖明确、功能独立、数据流可预测、方便测试和持续扩展的现代 Android 应用架构。

整体以 Feature-based Modular Architecture 作为模块组织基础，以 MVVM + UDF 作为 Feature 内部的 UI 架构，以 Clean Architecture 作为业务和数据分层基础。

通过 App Layer 统一协调应用级功能，通过 Domain 和 Data 层统一管理业务规则与数据访问，通过 Core Layer 提供共享基础设施。

最终实现：

- 功能模块之间低耦合。
- Feature 内部职责清晰。
- UI 状态统一且可预测。
- 业务逻辑独立于 UI。
- 数据访问统一且可替换。
- 跨模块协作有明确边界。
- 核心逻辑易于测试。
- 项目能够持续扩展和维护。

