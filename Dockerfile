FROM eclipse-temurin:23-jdk

# 设置工作目录
WORKDIR /app

# 复制 .env 文件到容器中
COPY .env /app/.env

# 复制打包好的可执行 JAR 到容器中
COPY build/libs/ktor-physicists-card-server-all.jar /app/app.jar

# 暴露端口（容器外可访问）
EXPOSE 8080

# 启动时指定监听端口
ENTRYPOINT ["java", "-server", "-Xms256m", "-Xmx512m", "-jar", "/app/app.jar", "-port=8080"]
