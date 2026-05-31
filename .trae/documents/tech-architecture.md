## 1. 架构设计

```mermaid
flowchart TB
    subgraph "传感器层"
        S1["冷柜水分传感器"]
        S2["地面溢水探头"]
    end

    subgraph "后端服务 - Spring Boot"
        API["REST API Controller"]
        WS["WebSocket Handler"]
        SVC["传感器数据服务"]
        ALARM["报警判定服务"]
        DISPATCH["保洁派单服务"]
    end

    subgraph "数据层"
        DB[("MySQL 数据库")]
    end

    subgraph "前端展示 - Vue3"
        DASH["监控大屏"]
        ALMVIEW["报警管理"]
        DISPVIEW["保洁派单"]
        SETTING["系统设置"]
    end

    S1 -->|"HTTP POST 每2秒"| API
    S2 -->|"HTTP POST 每2秒"| API
    API --> SVC
    SVC --> ALARM
    ALARM -->|"超阈值"| DISPATCH
    SVC --> DB
    DISPATCH --> DB
    SVC --> WS
    ALARM --> WS
    DISPATCH --> WS
    WS -->|"推送数据"| DASH
    WS -->|"推送报警"| ALMVIEW
    WS -->|"推送派单"| DISPVIEW
    DASH -->|"REST API"| API
    ALMVIEW -->|"REST API"| API
    DISPVIEW -->|"REST API"| API
    SETTING -->|"REST API"| API
```

## 2. 技术说明

- 前端：Vue3 + TypeScript + Vite + Tailwind CSS + Vue Router + Pinia
- 初始化工具：Vite (vue-ts 模板)
- 后端：Spring Boot 3.x + Java 17 + Maven
- 数据库：MySQL 8.0
- 实时通信：WebSocket (Spring WebSocket + STOMP)
- 前端图表：ECharts 5.x

## 3. 路由定义

| 路由 | 用途 |
|------|------|
| / | 监控大屏 - 超市平面布局与实时湿度展示 |
| /alarms | 报警管理 - 报警记录查看与处置 |
| /dispatches | 保洁派单 - 派单列表与状态管理 |
| /sensors | 传感器管理 - 传感器配置与状态 |
| /settings | 系统设置 - 阈值与用户管理 |

## 4. API 定义

### 4.1 传感器数据上报

```typescript
POST /api/sensor-data
Request:
{
  sensorId: string       // 传感器唯一标识
  waterDepth: number     // 积水深度 (mm)
  humidity: number       // 地面湿度 (%)
  timestamp: string      // ISO8601 时间戳
}
Response:
{
  code: number           // 0=成功
  message: string
  alarmTriggered: boolean // 是否触发报警
}
```

### 4.2 查询传感器最新数据

```typescript
GET /api/sensor-data/latest
Response:
{
  code: number
  data: Array<{
    sensorId: string
    areaName: string
    waterDepth: number
    humidity: number
    status: "normal" | "warning" | "alarm"
    timestamp: string
  }>
}
```

### 4.3 报警记录

```typescript
GET /api/alarms?page=1&size=20&area=&status=
Response:
{
  code: number
  data: {
    total: number
    items: Array<{
      id: number
      sensorId: string
      areaName: string
      waterDepth: number
      humidity: number
      threshold: number
      status: "pending" | "confirmed" | "resolved"
      createdAt: string
      confirmedAt: string | null
      confirmedBy: string | null
    }>
  }
}

PUT /api/alarms/{id}/confirm
Request:
{
  confirmedBy: string
}
```

### 4.4 保洁派单

```typescript
GET /api/dispatches?page=1&size=20&status=
Response:
{
  code: number
  data: {
    total: number
    items: Array<{
      id: number
      alarmId: number
      areaName: string
      cleanerName: string
      status: "pending" | "processing" | "completed"
      createdAt: string
      startedAt: string | null
      completedAt: string | null
      remark: string | null
    }>
  }
}

PUT /api/dispatches/{id}/status
Request:
{
  status: "processing" | "completed"
  remark?: string
}
```

### 4.5 传感器管理

```typescript
GET /api/sensors
Response:
{
  code: number
  data: Array<{
    id: number
    sensorId: string
    areaName: string
    type: "water_depth" | "humidity"
    status: "online" | "offline"
    threshold: number
    x: number    // 平面图 X 坐标
    y: number    // 平面图 Y 坐标
  }>
}

PUT /api/sensors/{id}
Request:
{
  areaName?: string
  threshold?: number
  x?: number
  y?: number
}
```

### 4.6 系统设置

```typescript
GET /api/settings/thresholds
Response:
{
  code: number
  data: Array<{
    areaName: string
    waterDepthThreshold: number   // 积水深度阈值 (mm)
    humidityThreshold: number     // 湿度阈值 (%)
  }>
}

PUT /api/settings/thresholds
Request:
{
  areaName: string
  waterDepthThreshold: number
  humidityThreshold: number
}
```

### 4.7 WebSocket 推送消息格式

```typescript
// 传感器数据更新
{
  type: "SENSOR_DATA"
  payload: {
    sensorId: string
    areaName: string
    waterDepth: number
    humidity: number
    status: "normal" | "warning" | "alarm"
    timestamp: string
  }
}

// 报警通知
{
  type: "ALARM"
  payload: {
    alarmId: number
    sensorId: string
    areaName: string
    waterDepth: number
    humidity: number
    dispatchId: number
    timestamp: string
  }
}

// 派单状态更新
{
  type: "DISPATCH_UPDATE"
  payload: {
    dispatchId: number
    status: "pending" | "processing" | "completed"
    timestamp: string
  }
}
```

## 5. 服务端架构图

```mermaid
flowchart LR
    subgraph "Controller 层"
        C1["SensorDataController"]
        C2["AlarmController"]
        C3["DispatchController"]
        C4["SensorController"]
        C5["SettingsController"]
    end

    subgraph "Service 层"
        S1["SensorDataService"]
        S2["AlarmService"]
        S3["DispatchService"]
        S4["WebSocketService"]
    end

    subgraph "Repository 层"
        R1["SensorDataRepository"]
        R2["AlarmRepository"]
        R3["DispatchRepository"]
        R4["SensorRepository"]
        R5["SettingsRepository"]
    end

    C1 --> S1
    C2 --> S2
    C3 --> S3
    C4 --> S1
    C5 --> S3

    S1 --> R1
    S1 --> R4
    S1 --> S2
    S1 --> S4
    S2 --> R2
    S2 --> S3
    S2 --> S4
    S3 --> R3
    S3 --> S4

    R1 --> DB[("MySQL")]
    R2 --> DB
    R3 --> DB
    R4 --> DB
    R5 --> DB
```

## 6. 数据模型

### 6.1 数据模型定义

```mermaid
erdiagram
    "sensor" {
        int id PK
        varchar sensor_id UK
        varchar area_name
        varchar type
        decimal threshold
        decimal pos_x
        decimal pos_y
        tinyint online
        datetime created_at
        datetime updated_at
    }

    "sensor_data" {
        bigint id PK
        varchar sensor_id FK
        decimal water_depth
        decimal humidity
        datetime reported_at
    }

    "alarm" {
        bigint id PK
        varchar sensor_id FK
        varchar area_name
        decimal water_depth
        decimal humidity
        decimal threshold
        varchar status
        varchar confirmed_by
        datetime confirmed_at
        datetime created_at
    }

    "dispatch" {
        bigint id PK
        bigint alarm_id FK
        varchar area_name
        varchar cleaner_name
        varchar status
        datetime started_at
        datetime completed_at
        varchar remark
        datetime created_at
    }

    "threshold_config" {
        int id PK
        varchar area_name UK
        decimal water_depth_threshold
        decimal humidity_threshold
        datetime updated_at
    }

    "sensor" ||--o{ "sensor_data" : "has"
    "sensor" ||--o{ "alarm" : "triggers"
    "alarm" ||--o| "dispatch" : "creates"
```

### 6.2 数据定义语言

```sql
CREATE DATABASE IF NOT EXISTS supermarket_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE supermarket_monitor;

CREATE TABLE sensor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sensor_id VARCHAR(64) NOT NULL UNIQUE,
    area_name VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL DEFAULT 'water_depth',
    threshold DECIMAL(6,2) NOT NULL DEFAULT 5.00,
    pos_x DECIMAL(6,2) DEFAULT 0,
    pos_y DECIMAL(6,2) DEFAULT 0,
    online TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sensor_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sensor_id VARCHAR(64) NOT NULL,
    water_depth DECIMAL(6,2) NOT NULL DEFAULT 0,
    humidity DECIMAL(6,2) NOT NULL DEFAULT 0,
    reported_at DATETIME NOT NULL,
    INDEX idx_sensor_id (sensor_id),
    INDEX idx_reported_at (reported_at)
);

CREATE TABLE alarm (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sensor_id VARCHAR(64) NOT NULL,
    area_name VARCHAR(128) NOT NULL,
    water_depth DECIMAL(6,2) NOT NULL,
    humidity DECIMAL(6,2) NOT NULL,
    threshold DECIMAL(6,2) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'pending',
    confirmed_by VARCHAR(64) DEFAULT NULL,
    confirmed_at DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sensor_id (sensor_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
);

CREATE TABLE dispatch (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alarm_id BIGINT NOT NULL,
    area_name VARCHAR(128) NOT NULL,
    cleaner_name VARCHAR(64) NOT NULL DEFAULT '待分配',
    status VARCHAR(32) NOT NULL DEFAULT 'pending',
    started_at DATETIME DEFAULT NULL,
    completed_at DATETIME DEFAULT NULL,
    remark VARCHAR(512) DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_alarm_id (alarm_id),
    INDEX idx_status (status),
    FOREIGN KEY (alarm_id) REFERENCES alarm(id)
);

CREATE TABLE threshold_config (
    id INT AUTO_INCREMENT PRIMARY KEY,
    area_name VARCHAR(128) NOT NULL UNIQUE,
    water_depth_threshold DECIMAL(6,2) NOT NULL DEFAULT 5.00,
    humidity_threshold DECIMAL(6,2) NOT NULL DEFAULT 80.00,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO sensor (sensor_id, area_name, type, threshold, pos_x, pos_y) VALUES
('WS-001', 'A区-冷柜1号', 'water_depth', 5.00, 120, 200),
('WS-002', 'A区-冷柜2号', 'water_depth', 5.00, 280, 200),
('WS-003', 'B区-冷柜3号', 'water_depth', 5.00, 450, 200),
('WS-004', 'B区-冷柜4号', 'water_depth', 5.00, 610, 200),
('HP-001', 'A区-地面1号', 'humidity', 80.00, 120, 340),
('HP-002', 'A区-地面2号', 'humidity', 80.00, 280, 340),
('HP-003', 'B区-地面3号', 'humidity', 80.00, 450, 340),
('HP-004', 'B区-地面4号', 'humidity', 80.00, 610, 340);

INSERT INTO threshold_config (area_name, water_depth_threshold, humidity_threshold) VALUES
('A区', 5.00, 80.00),
('B区', 5.00, 80.00);
```
