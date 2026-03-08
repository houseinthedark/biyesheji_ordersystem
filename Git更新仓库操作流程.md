# 将本地工程更新到 GitHub 的操作流程

## 一、确认不提交的内容（编译包等）

当前根目录 `.gitignore` 已排除以下内容，**不会被提交**：

- **前端**：`node_modules/`、`dist/`、`unpackage/`（用户端）、管理端下的 `node_modules/` 与 `dist/`
- **后端**：`target/`、`*.log`、`.mvn/`、`mvnw`、`mvnw.cmd`
- **IDE**：`.idea/`、`.vscode/`
- **系统**：`.DS_Store`、`Thumbs.db`

若之前曾误提交过这些目录，需要先从 Git 里移除（见下文「可选」步骤）。

---

## 二、推荐操作流程

在项目根目录 `点餐系统` 下打开终端（PowerShell 或 Git Bash），按顺序执行。

### 1. 查看当前状态

```bash
cd "d:\workspace\点餐系统"
git status
```

确认列表中**没有** `node_modules`、`target`、`unpackage`、`dist` 等路径；若有，说明已被跟踪，需按「可选」处理。

### 2. 添加要提交的变更

只添加源码、配置、SQL 等工程文件（编译产物已被 .gitignore 忽略）：

```bash
# 添加所有已修改、新增、删除的文件（遵守 .gitignore）
git add -A
```

再次检查将要提交的内容（避免误加编译包）：

```bash
git status
```

若列表里出现不应提交的路径，用下面命令从暂存区移除（不删本地文件）：

```bash
git reset HEAD -- 路径/或/文件
```

### 3. 提交

```bash
git commit -m "精简数据库：移除未使用表与列，并同步到 v2 初始化脚本"
```

说明：提交信息可按你本次实际改动自行修改。

### 4. 推送到 GitHub

若当前分支是 `main` 且远程名为 `origin`：

```bash
git push origin main
```

若分支是 `master`：

```bash
git push origin master
```

若首次推送或远程分支名不同，按你实际设置的远程名和分支名替换 `origin` 与 `main`/`master`。

---

## 三、可选：曾误提交过编译包时

若 `git status` 里仍出现 `unpackage`、`target`、`node_modules`、`dist` 等，说明它们曾被提交过，需要从版本库中移除（保留本地文件）：

```bash
# 从 Git 中移除，但保留本地文件（需已写在 .gitignore 中）
git rm -r --cached "前端/点餐系统-用户端/unpackage" 2>nul
git rm -r --cached "前端/点餐系统-管理端/node_modules" 2>nul
git rm -r --cached "前端/点餐系统-管理端/dist" 2>nul
git rm -r --cached "后端/order-system-back/target" 2>nul
git status
```

然后执行 `git add -A`、`git commit`、`git push`。之后这些目录将不再被跟踪。

---

## 四、简要流程一览

| 步骤 | 命令 |
|------|------|
| 1. 进入项目根目录 | `cd "d:\workspace\点餐系统"` |
| 2. 查看状态 | `git status` |
| 3. 添加变更（遵守 .gitignore） | `git add -A` |
| 4. 再次确认 | `git status` |
| 5. 提交 | `git commit -m "你的提交说明"` |
| 6. 推送 | `git push origin main`（或你的分支名） |

按上述流程操作即可只把**工程文件差异**更新到厂库，不包含编译包。

---

## 五、针对你当前 status 的说明

你当前在 **master** 分支，且状态里**没有**出现 `node_modules`、`target`、`unpackage`、`dist`，说明编译包已被正确忽略，可以直接按下面顺序执行。

### 1. 添加所有变更（含新增、修改、删除）

```bash
git add -A
```

### 2. 可选：不提交 IDE 配置

若不想把 `.idea` 的修改推上去（仅保留本地 IDE 配置），执行：

```bash
git restore --staged "后端/order-system-back/.idea/sqldialects.xml"
git restore --staged "后端/order-system-back/.idea/vcs.xml"
```

（若路径在 PowerShell 里报错，可改用：`git restore --staged 后端/order-system-back/.idea/`）

### 3. 再查一次状态

```bash
git status
```

确认暂存区里是你想提交的工程文件（前端/后端源码、SQL、配置、文档等）。

### 4. 提交并推送

```bash
git commit -m "功能与数据库精简：前端/管理端/后端更新，数据库 v2 初始化与冗余表列清理"
git push origin master
```

你当前有**未跟踪**的新文件（如 `init_full_v2.sql`、`drop_unused_columns.sql`、`Git更新仓库操作流程.md`、新页面与后端类等），`git add -A` 会把它们一并加入；删除的静态图片和旧 SQL 也会作为“删除”被提交，这样仓库就和本地工程一致，且不包含编译包。
