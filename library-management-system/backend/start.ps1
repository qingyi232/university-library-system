# 高校图书馆管理系统后端启动脚本
# PowerShell启动脚本

Write-Host "==================================" -ForegroundColor Green
Write-Host "启动高校图书馆管理系统后端服务..." -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Green

# 检查Java环境
Write-Host "检查Java环境..." -ForegroundColor Yellow
java -version
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误：Java未安装或未配置环境变量！" -ForegroundColor Red
    exit 1
}

# 检查MySQL连接
Write-Host "检查MySQL数据库连接..." -ForegroundColor Yellow
$mysqlTest = mysql -u root -p -e "USE library_management; SELECT 1;" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "警告：MySQL连接失败，请确保MySQL服务运行且数据库已创建！" -ForegroundColor Yellow
}

# 设置类路径
$CLASSPATH = "target\classes"

# 添加依赖库路径（如果存在）
if (Test-Path "target\dependency") {
    $CLASSPATH += ";target\dependency\*"
}

# 添加Maven依赖（如果存在）
if (Test-Path "$env:USERPROFILE\.m2\repository") {
    Write-Host "找到Maven本地仓库..." -ForegroundColor Green
    # 主要依赖路径
    $mavenRepo = "$env:USERPROFILE\.m2\repository"
    $springBootVersion = "3.2.1"
    $mysqlVersion = "8.0.33"
    
    # Spring Boot依赖
    $CLASSPATH += ";$mavenRepo\org\springframework\boot\spring-boot-starter-web\$springBootVersion\*"
    $CLASSPATH += ";$mavenRepo\org\springframework\boot\spring-boot-starter-data-jpa\$springBootVersion\*"
    $CLASSPATH += ";$mavenRepo\org\springframework\boot\spring-boot-starter-security\$springBootVersion\*"
    
    # MySQL依赖
    $CLASSPATH += ";$mavenRepo\mysql\mysql-connector-java\$mysqlVersion\*"
    
    # MyBatis Plus依赖
    $CLASSPATH += ";$mavenRepo\com\baomidou\mybatis-plus-boot-starter\3.5.5\*"
}

Write-Host "类路径配置完成" -ForegroundColor Green
Write-Host "启动SpringBoot应用..." -ForegroundColor Yellow

# 启动应用
java -cp $CLASSPATH com.library.LibraryManagementApplication

Write-Host "应用已退出" -ForegroundColor Yellow
