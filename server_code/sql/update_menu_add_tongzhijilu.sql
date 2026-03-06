-- ============================================
-- 添加通知记录菜单到后台管理系统
-- ============================================

-- 方法1：直接在系统管理菜单下添加通知记录子菜单
-- 先查看当前菜单内容
-- SELECT menujson FROM menu WHERE id = 1;

-- 更新菜单，在系统管理下添加通知记录菜单
UPDATE menu 
SET menujson = REPLACE(
    menujson,
    '{"child":[{"allButtons":["查看","修改","删除"],"appFrontIcon":"cuIcon-settings","buttons":["查看","修改","删除"],"classname":"syslog","menu":"操作日志","menuJump":"列表","tableName":"syslog"}],"fontClass":"icon-common3","menu":"系统管理","unicode":"&#xed7b;"}',
    '{"child":[{"allButtons":["查看","修改","删除"],"appFrontIcon":"cuIcon-settings","buttons":["查看","修改","删除"],"classname":"syslog","menu":"操作日志","menuJump":"列表","tableName":"syslog"},{"allButtons":["查看","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common3","menu":"系统管理","unicode":"&#xed7b;"}'
)
WHERE id = 1;

-- 如果上面的SQL没有生效（可能是因为JSON格式不完全匹配），请使用下面的方法：

-- 方法2：手动构建完整的菜单JSON（推荐）
-- 1. 先导出当前菜单JSON
-- SELECT menujson FROM menu WHERE id = 1 INTO OUTFILE '/tmp/menu_backup.json';

-- 2. 在导出的JSON中找到"系统管理"部分，在其child数组中添加：
/*
{
    "allButtons": ["查看", "删除", "重试"],
    "appFrontIcon": "cuIcon-notice",
    "buttons": ["查看", "删除", "重试"],
    "classname": "tongzhijilu",
    "menu": "通知记录",
    "menuJump": "列表",
    "tableName": "tongzhijilu"
}
*/

-- 方法3：使用程序方式更新（最可靠）
-- 由于菜单JSON比较复杂，建议通过后台管理系统的"菜单管理"功能手动添加

-- 添加菜单的SQL语句（如果系统支持直接插入菜单项）
-- 注意：这需要根据实际的菜单表结构调整

-- 检查更新是否成功
SELECT 
    CASE 
        WHEN menujson LIKE '%tongzhijilu%' THEN '菜单添加成功'
        ELSE '菜单添加失败，请手动添加'
    END as result
FROM menu 
WHERE id = 1;
