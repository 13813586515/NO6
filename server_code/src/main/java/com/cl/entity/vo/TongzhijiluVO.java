package com.cl.entity.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 通知记录
 * 后端返回视图实体辅助类
 */
public class TongzhijiluVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 通知编号
     */
    private String tongzhibianhao;

    /**
     * 医生账号
     */
    private String yishengzhanghao;

    /**
     * 用户账号
     */
    private String zhanghao;

    /**
     * 通知类型（1-预约成功通知 2-就诊前提醒 3-就诊当天提醒）
     */
    private Integer tongzhileixing;

    /**
     * 通知内容
     */
    private String tongzhineirong;

    /**
     * 发送状态（0-待发送 1-发送成功 2-发送失败）
     */
    private Integer fasongzhuangtai;

    /**
     * 失败原因
     */
    private String shibaiyuanyin;

    /**
     * 重试次数
     */
    private Integer chongshicishu;

    /**
     * 预约id
     */
    private Long yuyueid;

    /**
     * 就诊时间
     */
    private Date jiuzhenshijian;

    /**
     * 计划发送时间
     */
    private Date jihuafasongshijian;

    /**
     * 实际发送时间
     */
    private Date shijifasongshijian;

    /**
     * 创建时间
     */
    private Date addtime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTongzhibianhao() {
        return tongzhibianhao;
    }

    public void setTongzhibianhao(String tongzhibianhao) {
        this.tongzhibianhao = tongzhibianhao;
    }

    public String getYishengzhanghao() {
        return yishengzhanghao;
    }

    public void setYishengzhanghao(String yishengzhanghao) {
        this.yishengzhanghao = yishengzhanghao;
    }

    public String getZhanghao() {
        return zhanghao;
    }

    public void setZhanghao(String zhanghao) {
        this.zhanghao = zhanghao;
    }

    public Integer getTongzhileixing() {
        return tongzhileixing;
    }

    public void setTongzhileixing(Integer tongzhileixing) {
        this.tongzhileixing = tongzhileixing;
    }

    public String getTongzhineirong() {
        return tongzhineirong;
    }

    public void setTongzhineirong(String tongzhineirong) {
        this.tongzhineirong = tongzhineirong;
    }

    public Integer getFasongzhuangtai() {
        return fasongzhuangtai;
    }

    public void setFasongzhuangtai(Integer fasongzhuangtai) {
        this.fasongzhuangtai = fasongzhuangtai;
    }

    public String getShibaiyuanyin() {
        return shibaiyuanyin;
    }

    public void setShibaiyuanyin(String shibaiyuanyin) {
        this.shibaiyuanyin = shibaiyuanyin;
    }

    public Integer getChongshicishu() {
        return chongshicishu;
    }

    public void setChongshicishu(Integer chongshicishu) {
        this.chongshicishu = chongshicishu;
    }

    public Long getYuyueid() {
        return yuyueid;
    }

    public void setYuyueid(Long yuyueid) {
        this.yuyueid = yuyueid;
    }

    public Date getJiuzhenshijian() {
        return jiuzhenshijian;
    }

    public void setJiuzhenshijian(Date jiuzhenshijian) {
        this.jiuzhenshijian = jiuzhenshijian;
    }

    public Date getJihuafasongshijian() {
        return jihuafasongshijian;
    }

    public void setJihuafasongshijian(Date jihuafasongshijian) {
        this.jihuafasongshijian = jihuafasongshijian;
    }

    public Date getShijifasongshijian() {
        return shijifasongshijian;
    }

    public void setShijifasongshijian(Date shijifasongshijian) {
        this.shijifasongshijian = shijifasongshijian;
    }

    public Date getAddtime() {
        return addtime;
    }

    public void setAddtime(Date addtime) {
        this.addtime = addtime;
    }
}
