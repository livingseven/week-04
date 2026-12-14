#!/usr/bin/env bash
# Week-04 一键验证脚本（在那台 Linux 电脑上跑）
# 测试用 H2 内存库，不需要 MySQL；只有运行程序才需要 MySQL。
set -e

echo "========== 1. 环境检查 =========="
java -version
mvn -v

echo "========== 2. 跑测试（H2，无需 MySQL）==========="
mvn -B -ntp test

echo "========== 3. 打包（跳过测试，测试上一步已跑）==========="
mvn -B -ntp package -DskipTests

echo "========== 4. 产物 =========="
ls -lh target/task-api-0.4.0-SNAPSHOT.jar

echo ""
echo "全部通过。下一步："
echo "  1) 清空数据库后建表：mysql -u root -p < init.sql"
echo "  2) java -jar target/task-api-0.4.0-SNAPSHOT.jar"
echo "  3) 打开 http://localhost:8080/swagger-ui.html 演示三模块核心流程"
