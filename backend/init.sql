-- QuantPro 数据库初始化 SQL
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4

CREATE DATABASE IF NOT EXISTS quantpro DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quantpro;

-- ===== 用户表 =====
CREATE TABLE IF NOT EXISTS users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  uid           VARCHAR(32)   NOT NULL UNIQUE COMMENT '用户唯一ID',
  email         VARCHAR(128)  NOT NULL UNIQUE COMMENT '邮箱',
  password_hash VARCHAR(256)  NOT NULL COMMENT 'bcrypt 哈希',
  nickname      VARCHAR(64)   DEFAULT 'QuantPro用户',
  avatar        VARCHAR(512)  DEFAULT '',
  is_vip        TINYINT(1)    DEFAULT 0,
  is_auth       TINYINT(1)    DEFAULT 0 COMMENT 'KYC 认证',
  is_active     TINYINT(1)    DEFAULT 1 COMMENT '是否启用，0=封禁',
  vip_expire_date VARCHAR(20) DEFAULT '',
  invite_code   VARCHAR(16)   DEFAULT '' COMMENT '自己的邀请码',
  invited_by    VARCHAR(16)   DEFAULT '' COMMENT '被谁邀请',
  total_asset   VARCHAR(32)   DEFAULT '0.00',
  profit_rate   FLOAT         DEFAULT 0.0,
  `rank`        INT           DEFAULT 0,
  today_profit  FLOAT         DEFAULT 0.0,
  today_rate    FLOAT         DEFAULT 0.0,
  created_at    DATETIME      DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_uid (uid),
  INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== API Key 表 =====
CREATE TABLE IF NOT EXISTS api_keys (
  id                    INT AUTO_INCREMENT PRIMARY KEY,
  key_id                VARCHAR(32)   NOT NULL UNIQUE,
  user_uid              VARCHAR(32)   NOT NULL,
  exchange              VARCHAR(32)   NOT NULL COMMENT 'okx/binance/bybit',
  exchange_name         VARCHAR(64)   DEFAULT '',
  remark_name           VARCHAR(64)   DEFAULT '' COMMENT '用户备注名',
  api_key_encrypted     TEXT          NOT NULL COMMENT 'AES-256-GCM 加密',
  secret_key_encrypted  TEXT          NOT NULL COMMENT 'AES-256-GCM 加密',
  passphrase_encrypted  TEXT          DEFAULT '' COMMENT 'OKX 专用',
  account_type          VARCHAR(32)   DEFAULT '' COMMENT '现货账户/合约账户/统一账户',
  account_type_key      VARCHAR(16)   DEFAULT '' COMMENT 'spot/contract/unified',
  enabled               TINYINT(1)    DEFAULT 1,
  running_strategies    JSON          COMMENT '运行中的策略名称列表',
  created_at            DATETIME      DEFAULT CURRENT_TIMESTAMP,
  updated_at            DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_uid (user_uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 策略表 =====
CREATE TABLE IF NOT EXISTS strategies (
  id                   INT AUTO_INCREMENT PRIMARY KEY,
  strategy_id          VARCHAR(32)   NOT NULL UNIQUE,
  `name`               VARCHAR(128)  NOT NULL,
  category             VARCHAR(32)   DEFAULT 'trend' COMMENT 'trend/grid/arbitrage/ai',
  description          TEXT,
  profit_rate          FLOAT         DEFAULT 0.0 COMMENT '总收益率%',
  max_drawdown         FLOAT         DEFAULT 0.0 COMMENT '最大回撤%',
  followers            INT           DEFAULT 0,
  monthly_return       FLOAT         DEFAULT 0.0 COMMENT '月均收益率%',
  risk_level           VARCHAR(16)   DEFAULT 'medium' COMMENT 'low/medium/high',
  account_type_support VARCHAR(16)   DEFAULT 'both' COMMENT 'spot/contract/both',
  supported_exchanges  JSON          COMMENT '支持的交易所列表',
  min_amount           FLOAT         DEFAULT 100.0 COMMENT '最低投入金额$',
  is_active            TINYINT(1)    DEFAULT 1 COMMENT '是否上架',
  created_at           DATETIME      DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 用户跟单记录 =====
CREATE TABLE IF NOT EXISTS user_strategies (
  id                   INT AUTO_INCREMENT PRIMARY KEY,
  follow_id            VARCHAR(32)   NOT NULL UNIQUE,
  user_uid             VARCHAR(32)   NOT NULL,
  strategy_id          VARCHAR(32)   NOT NULL,
  api_key_id           VARCHAR(32)   NOT NULL,
  invest_amount        FLOAT         DEFAULT 0.0,
  current_profit       FLOAT         DEFAULT 0.0,
  current_profit_rate  FLOAT         DEFAULT 0.0,
  started_at           DATETIME      COMMENT '最近一次启动时间',
  paused_at            DATETIME      COMMENT '最近一次暂停时间',
  stopped_at           DATETIME      COMMENT '停止跟单时间',
  stop_reason          VARCHAR(256)  DEFAULT '' COMMENT '停止原因',
  loss_rate            FLOAT         DEFAULT 0.0 COMMENT '亏损率百分比',
  duration_seconds     INT           DEFAULT 0 COMMENT '累计运行时长(秒)',
  `status`             VARCHAR(16)   DEFAULT 'running' COMMENT 'running/paused/stopped',
  followed_at          DATETIME      DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_uid (user_uid),
  INDEX idx_strategy_id (strategy_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 每日收益记录 =====
CREATE TABLE IF NOT EXISTS profit_records (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  user_uid      VARCHAR(32)   NOT NULL,
  date          VARCHAR(12)   NOT NULL COMMENT '2026-03-23',
  profit        FLOAT         DEFAULT 0.0,
  rate          FLOAT         DEFAULT 0.0,
  strategy_name VARCHAR(128)  DEFAULT '',
  created_at    DATETIME      DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_date (user_uid, date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 交易记录 =====
CREATE TABLE IF NOT EXISTS trade_records (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  record_id     VARCHAR(32)   NOT NULL UNIQUE,
  user_uid      VARCHAR(32)   NOT NULL,
  symbol        VARCHAR(32)   NOT NULL COMMENT 'BTC/USDT',
  side          VARCHAR(8)    NOT NULL COMMENT 'buy/sell',
  price         VARCHAR(32)   DEFAULT '0',
  amount        VARCHAR(32)   DEFAULT '0',
  total         VARCHAR(32)   DEFAULT '0',
  `status`      VARCHAR(16)   DEFAULT 'filled',
  exchange      VARCHAR(32)   DEFAULT '',
  strategy_name VARCHAR(128)  DEFAULT '',
  created_at    DATETIME      DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_uid (user_uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 止损记录 =====
CREATE TABLE IF NOT EXISTS stoploss_records (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  record_id     VARCHAR(32)   NOT NULL UNIQUE,
  user_uid      VARCHAR(32)   NOT NULL,
  strategy_name VARCHAR(128)  DEFAULT '',
  symbol        VARCHAR(32)   DEFAULT '',
  loss          FLOAT         DEFAULT 0.0,
  reason        VARCHAR(256)  DEFAULT '',
  trigger_at    DATETIME      DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_uid (user_uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 邮箱验证码 =====
CREATE TABLE IF NOT EXISTS email_codes (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  email       VARCHAR(128)  NOT NULL,
  code        VARCHAR(8)    NOT NULL,
  type        VARCHAR(16)   DEFAULT 'register' COMMENT 'register/reset',
  expire_at   DATETIME      NOT NULL,
  used        CHAR(1)       DEFAULT '0' COMMENT '0=未使用 1=已使用',
  created_at  DATETIME      DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 初始化策略数据（示例）=====
INSERT INTO strategies (strategy_id, name, category, description, profit_rate, max_drawdown, followers, monthly_return, risk_level, account_type_support, supported_exchanges, min_amount, is_active)
VALUES
  ('st_001', '黄金趋势策略', 'trend',     '跟随主流趋势，适合中线持仓', 32.5, 8.2,  1280, 5.6, 'medium', 'spot',     '["okx","binance"]',        1000, 1),
  ('st_002', 'BTC信号跟随',  'trend',     '基于链上信号自动执行买卖',   28.4, 6.5,  980,  4.2, 'medium', 'both',     '["okx","binance","bybit"]', 500,  1),
  ('st_003', '黄金网格策略', 'grid',      '区间震荡高频网格，稳定收益', 18.6, 5.1,  502,  2.9, 'low',    'spot',     '["okx"]',                  2000, 1),
  ('st_004', '低风险套利',   'arbitrage', '跨交易所价差套利策略',       12.3, 2.1,  380,  1.8, 'low',    'both',     '["binance","bybit"]',       5000, 0);
