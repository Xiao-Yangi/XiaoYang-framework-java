-- # 1、初始化数据库：创建nacos外接数据库frameworkjava_nacos_test和脚手架业务数据库frameworkjava_test
-- # 2、创建用户，用户名：yskdev 密码：ysk@123
-- # 3、授予yskdev用户特定权限

CREATE database if NOT EXISTS `frameworkjava_nacos_test` default character set utf8mb4 collate utf8mb4_general_ci;
CREATE database if NOT EXISTS `frameworkjava_test` default character set utf8mb4 collate utf8mb4_general_ci;

CREATE USER 'yskdev'@'%' IDENTIFIED BY 'ysk@123';
grant replication slave, replication client on *.* to 'yskdev'@'%';

GRANT ALL PRIVILEGES ON frameworkjava_nacos_test.* TO  'yskdev'@'%';
GRANT ALL PRIVILEGES ON frameworkjava_test.* TO  'yskdev'@'%';

FLUSH PRIVILEGES;
