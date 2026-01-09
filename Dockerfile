FROM 192.168.16.148:10004/paas/jdk-centos-amd64:21
STOPSIGNAL SIGTERM
RUN mkdir -p /opt/apps/config \
    /opt/dataease2.0/drivers/ \
    /opt/dataease2.0/cache/ \
    /opt/dataease2.0/data/map \
    /opt/dataease2.0/data/static-resource/ \
    /opt/dataease2.0/data/appearance/ \
    /opt/dataease2.0/data/exportData/ \
    /opt/dataease2.0/data/i8n/ \
    /opt/dataease2.0/data/plugin/

ADD drivers/* /opt/dataease2.0/drivers/
ADD mapFiles/ /opt/dataease2.0/data/map/
ADD staticResource/ /opt/dataease2.0/data/static-resource/

VOLUME /opt/apps/host_jar

COPY core/core-backend/target/CoreApplication.jar /opt/apps/container_jar/app.jar

ENV PARAMS=""
ENV JAVA_APP_JAR=/opt/apps/app.jar
ENV RUNNING_PORT=8100
ENV JAVA_OPTS=""
ENV JAR_PATH=""

ENTRYPOINT ["sh","-c","if [ -n \"${JAR_PATH}\" ]; then \
    if [ -f \"/opt/apps/host_jar/${JAR_PATH}\" ]; then \
        echo \"正确，目前容器启动的jar来自【主机】${JAR_PATH}\"; \
        exec java --add-opens java.base/java.net=ALL-UNNAMED -Dfile.encoding=utf-8 -Dloader.path=/opt/apps -Dspring.config.additional-location=/opt/apps/config/ $JAVA_OPTS -Duser.timezone=GMT+08 -Dsun.jnu.encoding=UTF-8 -jar /opt/apps/host_jar/${JAR_PATH} $PARAMS; \
    else \
        echo \"错误：未找到指定的JAR文件（主机路径(容器路径/opt/apps/host_jar对应的主机路径)/${JAR_PATH}）\" >&2; \
        exit 1; \
    fi; \
else \
    echo \"正确，目前容器启动默认的jar来自【容器】hpm-busi-support-api.jar\"; \
    exec java --add-opens java.base/java.net=ALL-UNNAMED -Dfile.encoding=utf-8 -Dloader.path=/opt/apps -Dspring.config.additional-location=/opt/apps/config/ $JAVA_OPTS -Duser.timezone=GMT+08 -Dsun.jnu.encoding=UTF-8 -jar /opt/apps/container_jar/app.jar $PARAMS; \
fi"]