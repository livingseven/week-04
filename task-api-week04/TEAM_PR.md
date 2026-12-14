# Week-04 团队 Git 流程（feature 分支 → PR → 合并 → 标签）

> 空仓库第一次推送要比对分支时，先确认 main 有内容；否则 PR 会提示无法比较。

## 1. 建分支并提交
```bash
cd "/你的路径/task-api-week04"    # 路径含单引号时务必用双引号包住
git checkout main
git pull origin main
git checkout -b feature/liyongqi
git status                         # 红色文件列表是正常的
git add .
git commit -m "feat: Week-04 三模块综合项目"
git status                         # 应显示干净的工作区
```

## 2. 推送（密码用 PAT，不是登录密码）
```bash
git push -u origin feature/liyongqi
```
- Username：GitHub 用户名
- Password：Personal Access Token（需勾 `repo` 和 `workflow`）

> 若报 `workflow scope denied`：PAT 漏勾 workflow，重新生成勾全；或网页手动加 ci.yml。

## 3. 开 PR 并合并
1. 浏览器打开仓库 → Pull requests → New pull request
2. base 选 `main`，compare 选 `feature/liyongqi`
3. 标题 `Week-04: 三模块综合项目测试版`，说明写 `31 个测试全通过`
4. 等 CI 绿勾 → 请组员 Approve → Merge pull request → Confirm merge

## 4. 打 week-04 标签
```bash
git checkout main
git pull origin main
git tag week-04
git push origin week-04
git ls-remote --tags origin        # 看到 week-04 即成功
```
网页验证：仓库首页 → Tags → 能看到 `week-04`。

## 5. 要留的截图
- `git branch` 显示 feature 分支
- PR 页面（改动列表 + CI 绿勾）
- Tags 页的 `week-04`
