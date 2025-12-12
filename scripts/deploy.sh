#!/bin/bash

# 部署脚本

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}开始部署单位额度管理系统后端...${NC}"

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker未安装${NC}"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}错误: Docker Compose未安装${NC}"
    exit 1
fi

# 构建应用
echo -e "${YELLOW}1. 构建应用...${NC}"
./scripts/build.sh

# 停止现有容器
echo -e "${YELLOW}2. 停止现有容器...${NC}"
docker-compose down

# 构建Docker镜像
echo -e "${YELLOW}3. 构建Docker镜像...${NC}"
docker-compose build

# 启动服务
echo -e "${YELLOW}4. 启动服务...${NC}"
docker-compose up -d

# 等待服务启动
echo -e "${YELLOW}5. 等待服务启动...${NC}"
sleep 30

# 检查服务状态
echo -e "${YELLOW}6. 检查服务状态...${NC}"
docker-compose ps

# 检查应用健康状态
echo -e "${YELLOW}7. 检查应用健康状态...${NC}"
for i in {1..10}; do
    if curl -f http://localhost:8080/api/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}应用启动成功！${NC}"
        break
    else
        echo -e "${YELLOW}等待应用启动... ($i/10)${NC}"
        sleep 5
    fi
done

# 显示访问信息
echo -e "${GREEN}部署完成！${NC}"
echo -e "应用访问地址: http://localhost:8080/api"
echo -e "API文档地址: http://localhost:8080/swagger-ui.html"
echo -e "健康检查地址: http://localhost:8080/api/actuator/health"
echo -e ""
echo -e "默认管理员账号:"
echo -e "  用户名: admin"
echo -e "  密码: admin123"
echo -e ""
echo -e "查看日志: docker-compose logs -f app"