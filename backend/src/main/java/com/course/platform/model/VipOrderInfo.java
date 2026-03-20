package com.course.platform.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.course.platform.enums.OrderStatus;
import com.course.platform.enums.VipPlanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("vip_order_info")
public class VipOrderInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("student_id")
    private Long studentId;

    @TableField("plan_type")
    private VipPlanType planType;

    private BigDecimal amount;
    private OrderStatus status;

    @TableField("pay_channel")
    private String payChannel;

    @TableField("pay_trade_no")
    private String payTradeNo;

    @TableField("vip_start_at")
    private LocalDateTime vipStartAt;

    @TableField("vip_end_at")
    private LocalDateTime vipEndAt;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("paid_at")
    private LocalDateTime paidAt;

    private String remark;

    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public VipPlanType getPlanType() {
        return planType;
    }

    public void setPlanType(VipPlanType planType) {
        this.planType = planType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public String getPayTradeNo() {
        return payTradeNo;
    }

    public void setPayTradeNo(String payTradeNo) {
        this.payTradeNo = payTradeNo;
    }

    public LocalDateTime getVipStartAt() {
        return vipStartAt;
    }

    public void setVipStartAt(LocalDateTime vipStartAt) {
        this.vipStartAt = vipStartAt;
    }

    public LocalDateTime getVipEndAt() {
        return vipEndAt;
    }

    public void setVipEndAt(LocalDateTime vipEndAt) {
        this.vipEndAt = vipEndAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }
}
