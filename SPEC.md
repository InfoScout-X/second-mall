# T1 第一批交付 · 数据库迁移

按 docs/08-任务拆分.md 的 T1 从空库迁移开始。参照 docs/02-数据契约.md 和 config/application.yml.example。
唯一允许的三个新增文件如下。

* 将 sql/ 中的两份 SQL 原样放入 src/main/resources/db/migration/，包括 UTF-8 注释和种子数据。
* 新增 src/main/resources/application-flyway.properties，启用 Spring Flyway，显式设置 classpath:db/migration 和 validate-on-migrate=true，不写数据库连接或密钥。

运行 node checks/migration.mjs schema 和 node --test checks/migration.mjs。CI 单独使用 MySQL 8 空库执行两次 mvn flyway:migrate，核实九张业务表、无外键、分类数据和迁移历史。不要在本地尝试联网或启动数据库。仅实现这一批，DO 和 MyBatis 映射另行交付。
