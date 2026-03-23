-- 本地测试账号，统一密码：123456
INSERT IGNORE INTO users (id, name, phone, password_hash, role, status, created_at) VALUES
  (1, '系统管理员', '13800000001', '$2a$10$NpH443kqx0bi5ans2xRU0uYhPgJWkMnij1Rkvnyq71kDhj6Mq.X3K', 'ADMIN', 'active', '2026-03-01 09:00:00'),
  (2, '刘昕', '13800000002', '$2a$10$NpH443kqx0bi5ans2xRU0uYhPgJWkMnij1Rkvnyq71kDhj6Mq.X3K', 'COACH', 'active', '2026-03-01 09:05:00'),
  (3, '周洁', '13800000003', '$2a$10$NpH443kqx0bi5ans2xRU0uYhPgJWkMnij1Rkvnyq71kDhj6Mq.X3K', 'COACH', 'active', '2026-03-01 09:10:00'),
  (4, '王敏', '13800000004', '$2a$10$NpH443kqx0bi5ans2xRU0uYhPgJWkMnij1Rkvnyq71kDhj6Mq.X3K', 'MEMBER', 'active', '2026-03-01 09:20:00'),
  (5, '陈浩', '13800000005', '$2a$10$NpH443kqx0bi5ans2xRU0uYhPgJWkMnij1Rkvnyq71kDhj6Mq.X3K', 'MEMBER', 'active', '2026-03-01 09:25:00');

INSERT IGNORE INTO members (id, user_id, coach_id, name, phone, gender, birthday, level, source, goal, target_body_fat, height, status, created_at) VALUES
  (1, 4, 2, '王敏', '13800000004', 'FEMALE', '1995-06-12', '黄金会员', '到店咨询', '减脂塑形', 19.0, 165.0, 'NORMAL', '2026-03-02 10:00:00'),
  (2, 5, 2, '陈浩', '13800000005', 'MALE', '1992-03-18', '白银会员', '线上预约', '增肌提升', 16.0, 178.0, 'PENDING', '2026-03-03 10:00:00'),
  (3, NULL, 3, '刘璐', '13800000006', 'FEMALE', '1990-11-02', '白金会员', '老会员转介绍', '产后恢复', 22.0, 168.0, 'ALERT', '2026-03-03 14:00:00');

INSERT IGNORE INTO member_coaches (id, member_id, coach_id, assigned_at, status) VALUES
  (1, 1, 2, '2026-03-02 10:05:00', 'active'),
  (2, 2, 2, '2026-03-03 10:05:00', 'active'),
  (3, 3, 3, '2026-03-03 14:05:00', 'active');

INSERT IGNORE INTO measurements (id, member_id, date, weight, body_fat, muscle_mass, bmi, waistline, created_by, created_at) VALUES
  (1, 1, '2026-02-01', 58.2, 24.2, 36.8, 21.4, 72.0, 2, '2026-02-01 11:00:00'),
  (2, 1, '2026-03-01', 56.4, 21.6, 38.0, 20.7, 68.0, 2, '2026-03-01 11:00:00'),
  (3, 1, '2026-03-18', 55.8, 20.9, 38.7, 20.5, 66.0, 2, '2026-03-18 11:00:00'),
  (4, 2, '2026-02-10', 72.5, 18.4, 41.2, 22.9, 82.0, 2, '2026-02-10 15:00:00'),
  (5, 2, '2026-03-12', 73.8, 17.6, 42.5, 23.3, 80.0, 2, '2026-03-12 15:00:00'),
  (6, 3, '2026-02-15', 61.3, 25.8, 35.4, 21.7, 75.0, 3, '2026-02-15 18:00:00'),
  (7, 3, '2026-03-14', 60.4, 24.9, 36.1, 21.4, 73.0, 3, '2026-03-14 18:00:00');

INSERT IGNORE INTO training_plans (id, member_id, coach_id, title, goal, status, total_weeks, progress_week, start_date, end_date, note, reference_measurement_date, reference_weight, reference_body_fat, reference_muscle_mass, created_at) VALUES
  (1, 1, 2, '减脂塑形一期', '目标体脂 19%', 'ACTIVE', 12, 4, '2026-02-20', NULL, '保持周训练频率', '2026-03-18', 55.8, 20.9, 38.7, '2026-02-20 09:00:00'),
  (2, 2, 2, '增肌强化计划', '提升上肢力量与肌肉量', 'PAUSED', 8, 2, '2026-03-01', '2026-04-30', '出差期间暂停', '2026-03-12', 73.8, 17.6, 42.5, '2026-03-01 09:30:00'),
  (3, 3, 3, '产后恢复计划', '恢复核心稳定与体态', 'ACTIVE', 10, 5, '2026-02-18', NULL, '控制训练强度', '2026-03-14', 60.4, 24.9, 36.1, '2026-02-18 13:00:00');

INSERT IGNORE INTO plan_items (id, plan_id, exercise, sets, reps, intensity, note, created_at) VALUES
  (1, 1, '深蹲', 4, 12, '70% 1RM', '控制下蹲节奏', '2026-02-20 09:10:00'),
  (2, 1, '划船机', 3, 15, '中等强度', '保持心率区间', '2026-02-20 09:12:00'),
  (3, 2, '卧推', 5, 8, '75% 1RM', '关注肩部稳定', '2026-03-01 09:40:00'),
  (4, 3, '臀桥', 4, 15, '自重', '骨盆稳定优先', '2026-02-18 13:10:00');
SET NAMES utf8mb4;
