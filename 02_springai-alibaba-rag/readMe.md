# redis增强
# 拉取 redis-stack 镜像
docker pull redis/redis-stack:latest

# 或者一次性运行（如果拉取成功）
docker run -d --name redis-stack -p 6379:6379 -p 8001:8001 redis/redis-stack:latest