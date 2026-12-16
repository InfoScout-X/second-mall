# T1 第二批验收

仅交付 docs/08 的 T1 剩余部分。迁移已完成，按 docs/01 和 docs/02 对 9 张表新增 9 个 DO 和 9 个 Mapper XML 骨架。以 checks/domain.mjs 中 classes 及 types 对照 sql/V1__schema.sql，所有列必须覆盖一次。禁止修改迁移、基座或新增接口、业务 SQL。

* src/main/java/com/yufan/secondmall/{area}/domain/{Entity}DO.java，public class，Lombok @Getter @Setter，私有包装字段。一列一字段，bigint 用 Long，普通 tinyint 和 int 用 Integer，varchar 用 String，decimal 用 BigDecimal，datetime 用 LocalDateTime。下划线转驼峰。is_deleted 用 Boolean deleted，is_default 用 Boolean defaultAddress，避开 Java 保留字。
* src/main/resources/mapper/{area}/{Entity}Mapper.xml，标准 MyBatis 3 Mapper DOCTYPE，namespace 为 com.yufan.secondmall.{area}.dao.{Entity}Mapper。单个 BaseResultMap，type 写 DO 全限定名，主键用 id，其余用 result，显式 column 和 property。
* 本地运行 node checks/domain.mjs types 和 node --test checks/domain.mjs。CI 另行使用 JDK 21、Lombok 和 MyBatis 编译与加载 XML。保持简洁，所有 18 个文件合计不超过 700 行。
