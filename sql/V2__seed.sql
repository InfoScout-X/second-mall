-- =============================================================
-- 二手集市 分类种子数据（Flyway V2）
-- 说明：分类 id 显式指定，便于文档与测试引用；运行期只读
-- =============================================================

SET NAMES utf8mb4;
SET time_zone = '+00:00';

INSERT INTO category (id, parent_id, name, sort_no, create_time, update_time) VALUES
  (1,  0, '数码', 10, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (2,  0, '图书', 20, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (3,  0, '服饰', 30, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (4,  0, '家居', 40, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (5,  0, '运动', 50, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (6,  0, '其他', 60, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (11, 1, '手机', 1, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (12, 1, '电脑', 2, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (13, 1, '相机', 3, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (14, 1, '耳机', 4, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (21, 2, '教材', 1, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (22, 2, '小说', 2, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (23, 2, '考试辅导', 3, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (31, 3, '男装', 1, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (32, 3, '女装', 2, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (41, 4, '家具', 1, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (42, 4, '小家电', 2, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (51, 5, '健身器材', 1, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  (52, 5, '户外装备', 2, UTC_TIMESTAMP(), UTC_TIMESTAMP());

-- 测试与联调账号（密码由 T8 联调脚本调用注册接口创建后改角色，不在种子脚本里写假哈希）
-- 管理员：注册 U00000099 后执行
--   UPDATE user_account SET role = 2 WHERE user_no = 'U00000099';
