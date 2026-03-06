-- 添加通知记录菜单到后台管理系统
-- 首先检查菜单表中的现有菜单JSON，然后添加新的菜单项

-- 这个SQL需要在菜单表中添加通知记录管理菜单
-- 执行前请备份数据

-- 添加通知记录菜单（作为系统管理下的子菜单）
-- 注意：这只是一个示例SQL，实际执行需要根据您的菜单表结构进行调整

-- 如果您的系统使用menu表存储菜单JSON，可以使用以下方式更新：

-- 1. 先查询现有菜单
-- SELECT * FROM menu WHERE id = 1;

-- 2. 在backMenu中添加通知记录管理菜单项
-- 需要将以下JSON添加到适当的位置：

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

-- 建议手动在后台管理系统的菜单管理中添加，或者使用以下SQL更新：

-- 更新菜单JSON（请根据实际情况修改）
-- UPDATE menu SET menujson = REPLACE(menujson, 
--     '{"child":[{"allButtons":["查看","修改","删除"],"appFrontIcon":"cuIcon-settings","buttons":["查看","修改","删除"],"classname":"syslog","menu":"操作日志","menuJump":"列表","tableName":"syslog"}],"fontClass":"icon-common3","menu":"系统管理","unicode":"&#xed7b;"}',
--     '{"child":[{"allButtons":["查看","修改","删除"],"appFrontIcon":"cuIcon-settings","buttons":["查看","修改","删除"],"classname":"syslog","menu":"操作日志","menuJump":"列表","tableName":"syslog"},{"allButtons":["查看","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common3","menu":"系统管理","unicode":"&#xed7b;"}'
-- ) WHERE id = 1;

-- 或者作为独立菜单添加
-- 插入新的菜单记录（如果需要）
-- INSERT INTO menu (menujson) VALUES ('[{"backMenu":[{"child":[{"allButtons":["查看","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common3","menu":"通知管理","unicode":"&#xed7b;"}]}');

-- ============================================
-- 更简单的方式：直接在现有菜单JSON中插入
-- ============================================

-- 请先在数据库中执行以下查询，查看当前菜单结构：
-- SELECT menujson FROM menu WHERE id = 1;

-- 然后将以下菜单项手动添加到backMenu数组中：
/*
{
    "child": [
        {
            "allButtons": ["查看", "删除", "重试"],
            "appFrontIcon": "cuIcon-notice",
            "buttons": ["查看", "删除", "重试"],
            "classname": "tongzhijilu",
            "menu": "通知记录",
            "menuJump": "列表",
            "tableName": "tongzhijilu"
        }
    ],
    "fontClass": "icon-common3",
    "menu": "通知管理",
    "unicode": "&#xed7b;"
}
*/

-- 或者直接添加到系统管理菜单下：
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
