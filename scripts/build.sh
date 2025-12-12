#!/bin/bash

# 构建脚本

echo "开始构建单位额度管理系统后端..."

# 检查Java版本
echo "检查Java版本..."
java -version

# 清理并编译
echo "清理并编译项目..."
mvn clean compile

# 运行测试
echo "运行单元测试..."
mvn test

# 打包
echo "打包应用..."
mvn package -DskipTests

# 检查jar文件是否生成
if [ -f "target/quota-management-1.0.0.jar" ]; then
    echo "构建成功！jar文件已生成：target/quota-management-1.0.0.jar"
else
    echo "构建失败！未找到jar文件"
    exit 1
fi

echo "构建完成！"