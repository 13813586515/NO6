package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.*;
import com.cl.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务类
 * 处理就诊通知的发送、重试等逻辑
 */
@Service
public class NotificationServiceImpl {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private YishengService yishengService;

    // 通知类型常量
    public static final int TYPE_APPOINTMENT_SUCCESS = 1;  // 预约成功通知
    public static final int TYPE_BEFORE_VISIT = 2;         // 就诊前提醒
    public static final int TYPE_VISIT_DAY = 3;            // 就诊当天提醒

    // 发送状态常量
    public static final int STATUS_PENDING = 0;    // 待发送
    public static final int STATUS_SUCCESS = 1;    // 发送成功
    public static final int STATUS_FAILED = 2;     // 发送失败

    // 最大重试次数
    public static final int MAX_RETRY_COUNT = 3;

    /**
     * 预约审核通过后，立即创建所有后续通知记录
     * @param yuyue 预约信息
     */
    @Transactional
    public void createNotificationsAfterApproval(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        String yuyuebianhao = yuyue.getYuyuebianhao();
        Long yuyueId = yuyue.getId();

        // 1. 创建预约成功通知（立即发送）
        createNotificationRecord(
            yuyue,
            TYPE_APPOINTMENT_SUCCESS,
            new Date(),
            buildAppointmentSuccessContent(yuyue)
        );

        // 2. 创建就诊前一天提醒
        Calendar beforeVisitCal = Calendar.getInstance();
        beforeVisitCal.setTime(yuyueTime);
        beforeVisitCal.add(Calendar.DAY_OF_MONTH, -1);
        beforeVisitCal.set(Calendar.HOUR_OF_DAY, 9);
        beforeVisitCal.set(Calendar.MINUTE, 0);
        beforeVisitCal.set(Calendar.SECOND, 0);

        createNotificationRecord(
            yuyue,
            TYPE_BEFORE_VISIT,
            beforeVisitCal.getTime(),
            buildBeforeVisitContent(yuyue)
        );

        // 3. 创建就诊当天提醒
        Calendar visitDayCal = Calendar.getInstance();
        visitDayCal.setTime(yuyueTime);
        visitDayCal.set(Calendar.HOUR_OF_DAY, 8);
        visitDayCal.set(Calendar.MINUTE, 0);
        visitDayCal.set(Calendar.SECOND, 0);

        createNotificationRecord(
            yuyue,
            TYPE_VISIT_DAY,
            visitDayCal.getTime(),
            buildVisitDayContent(yuyue)
        );

        // 4. 同时创建就诊通知记录（兼容原有功能）
        createJiuzhenTongzhi(yuyue);
    }

    /**
     * 创建通知记录
     */
    private void createNotificationRecord(YishengyuyueEntity yuyue, int type, Date planSendTime, String content) {
        TongzhijiluEntity record = new TongzhijiluEntity();
        record.setTongzhibianhao(generateTongzhiBianhao());
        record.setYishengzhanghao(yuyue.getYishengzhanghao());
        record.setZhanghao(yuyue.getZhanghao());
        record.setTongzhileixing(type);
        record.setTongzhineirong(content);
        record.setFasongzhuangtai(STATUS_PENDING);
        record.setChongshicishu(0);
        record.setYuyueid(yuyue.getId());
        record.setJiuzhenshijian(yuyue.getYuyueshijian());
        record.setJihuafasongshijian(planSendTime);
        record.setAddtime(new Date());

        tongzhijiluService.insert(record);

        // 如果是预约成功通知，立即发送
        if (type == TYPE_APPOINTMENT_SUCCESS) {
            sendNotificationImmediately(record);
        }
    }

    /**
     * 立即发送通知
     */
    @Async
    public void sendNotificationImmediately(TongzhijiluEntity record) {
        try {
            // 模拟发送通知（实际项目中这里调用短信API、推送服务等）
            boolean sendSuccess = doSendNotification(record);

            if (sendSuccess) {
                record.setFasongzhuangtai(STATUS_SUCCESS);
                record.setShijifasongshijian(new Date());
            } else {
                record.setFasongzhuangtai(STATUS_FAILED);
                record.setShibaiyuanyin("发送失败");
            }
        } catch (Exception e) {
            record.setFasongzhuangtai(STATUS_FAILED);
            record.setShibaiyuanyin(e.getMessage());
        }

        tongzhijiluService.updateById(record);
    }

    /**
     * 实际发送通知的方法
     * 这里模拟发送，实际项目中需要接入短信网关或推送服务
     */
    private boolean doSendNotification(TongzhijiluEntity record) {
        // TODO: 实际项目中这里调用短信API或推送服务
        // 例如：调用阿里云短信服务、腾讯云短信服务等

        // 模拟发送成功率95%
        double random = Math.random();
        return random > 0.05;
    }

    /**
     * 定时任务：检查并发送待发送的通知
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkAndSendPendingNotifications() {
        Date now = new Date();

        // 查询到达发送时间的待发送通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", STATUS_PENDING);
        wrapper.le("jihuafasongshijian", now);

        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(wrapper);

        for (TongzhijiluEntity record : pendingList) {
            sendNotificationImmediately(record);
        }
    }

    /**
     * 定时任务：重试发送失败的通知
     * 每5分钟执行一次
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数未超限的通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", STATUS_FAILED);
        wrapper.lt("chongshicishu", MAX_RETRY_COUNT);

        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(wrapper);

        for (TongzhijiluEntity record : failedList) {
            // 增加重试次数
            record.setChongshicishu(record.getChongshicishu() + 1);

            try {
                boolean sendSuccess = doSendNotification(record);

                if (sendSuccess) {
                    record.setFasongzhuangtai(STATUS_SUCCESS);
                    record.setShijifasongshijian(new Date());
                    record.setShibaiyuanyin(null);
                } else {
                    if (record.getChongshicishu() >= MAX_RETRY_COUNT) {
                        record.setShibaiyuanyin("重试次数已达上限，发送失败");
                    }
                }
            } catch (Exception e) {
                if (record.getChongshicishu() >= MAX_RETRY_COUNT) {
                    record.setShibaiyuanyin("重试次数已达上限: " + e.getMessage());
                }
            }

            tongzhijiluService.updateById(record);
        }
    }

    /**
     * 手动重试发送通知（供管理员使用）
     */
    public boolean manualRetryNotification(Long id) {
        TongzhijiluEntity record = tongzhijiluService.selectById(id);
        if (record == null) {
            return false;
        }

        try {
            boolean sendSuccess = doSendNotification(record);

            if (sendSuccess) {
                record.setFasongzhuangtai(STATUS_SUCCESS);
                record.setShijifasongshijian(new Date());
                record.setShibaiyuanyin(null);
            } else {
                record.setChongshicishu(record.getChongshicishu() + 1);
                record.setShibaiyuanyin("手动重试发送失败");
            }

            tongzhijiluService.updateById(record);
            return sendSuccess;
        } catch (Exception e) {
            record.setChongshicishu(record.getChongshicishu() + 1);
            record.setShibaiyuanyin("手动重试异常: " + e.getMessage());
            tongzhijiluService.updateById(record);
            return false;
        }
    }

    /**
     * 创建就诊通知（兼容原有功能）
     */
    private void createJiuzhenTongzhi(YishengyuyueEntity yuyue) {
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(generateTongzhiBianhao());
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setDianhua(yuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhi.setTongzhishijian(new Date());
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setShouji(yuyue.getShouji());
        tongzhi.setTongzhibeizhu("预约成功，就诊时间：" + formatDate(yuyue.getYuyueshijian()));
        tongzhi.setAddtime(new Date());

        jiuzhentongzhiService.insert(tongzhi);
    }

    /**
     * 生成通知编号
     */
    private String generateTongzhiBianhao() {
        return "TZ" + System.currentTimeMillis();
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }

    /**
     * 构建预约成功通知内容
     */
    private String buildAppointmentSuccessContent(YishengyuyueEntity yuyue) {
        return String.format(
            "【预约成功】您已成功预约医生%s的就诊，就诊时间：%s，请按时前往。",
            yuyue.getYishengzhanghao(),
            formatDate(yuyue.getYuyueshijian())
        );
    }

    /**
     * 构建就诊前提醒内容
     */
    private String buildBeforeVisitContent(YishengyuyueEntity yuyue) {
        return String.format(
            "【就诊提醒】您预约了明天%s的就诊，请提前做好准备，按时前往。",
            formatDate(yuyue.getYuyueshijian())
        );
    }

    /**
     * 构建就诊当天提醒内容
     */
    private String buildVisitDayContent(YishengyuyueEntity yuyue) {
        return String.format(
            "【就诊提醒】您今天%s有就诊安排，请准时到达。",
            formatDate(yuyue.getYuyueshijian())
        );
    }
}
