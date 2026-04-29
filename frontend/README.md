# Frontend

前端技术栈：`Vue 3 + TypeScript + Vite + Axios`

## 安装依赖

在当前目录执行：

```powershell
npm install
```

如果系统 `node` 或 `npm` 不稳定，优先使用根目录脚本和本机的 `E:\software\nodejs`。

## 本地开发

推荐直接从根目录执行：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start-frontend.ps1
```

如果已经进入当前目录，也可以执行：

```powershell
npm run dev -- --host 127.0.0.1 --port 5173
```

默认端口：`5173`

## 生产构建

推荐直接从根目录执行：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-frontend.ps1
```

构建产物位于 `dist/`。
