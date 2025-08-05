package demo.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "user_orders")
public class UserOrder {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_no", unique = true, nullable = false)
    private String orderNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "activity_type", nullable = false)
    private String activityType; // bargain, takeout, groupbuy
    
    @Column(name = "shop_name", nullable = false)
    private String shopName;
    
    @Column(name = "package_name")
    private String packageName;
    
    @Column(name = "package_desc")
    private String packageDesc;
    
    @Column(name = "original_price")
    private Double originalPrice;
    
    @Column(name = "current_price")
    private Double currentPrice;
    
    @Column(name = "bargain_amount")
    private Double bargainAmount;
    
    @Column(name = "requested_price")
    private Double requestedPrice;
    
    @Column(name = "status", nullable = false)
    private String status; // pending, confirmed, completed, cancelled
    
    @Column(name = "need_feedback", columnDefinition = "BIT(1)")
    private Boolean needFeedback;
    
    @Column(name = "rebate_rule")
    private String rebateRule;
    
    @Column(name = "feedback_submitted", columnDefinition = "BIT(1)")
    private Boolean feedbackSubmitted;
    
    @Column(name = "feedback_status")
    private String feedbackStatus; // pending, submitted, rejected
    
    @Column(name = "feedback_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime feedbackTime;
    
    @Column(name = "merchant_reply_note")
    private String merchantReplyNote;
    
    @Column(name = "merchant_reply_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime merchantReplyTime;
    
    @Column(name = "create_time", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @Column(name = "order_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderTime;
    
    @Column(name = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @Column(name = "actual_paid_amount")
    private Double actualPaidAmount; // 用户实际支付金额
    
    @Column(name = "payment_screenshot")
    private String paymentScreenshot; // 支付截图文件路径
    
    // 构造函数
    public UserOrder() {
        // 不在构造函数中设置时间，让Service层处理
    }
    
    // Getters and Setters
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
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getActivityType() {
        return activityType;
    }
    
    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
    
    public String getShopName() {
        return shopName;
    }
    
    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
    
    public String getPackageName() {
        return packageName;
    }
    
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public String getPackageDesc() {
        return packageDesc;
    }
    
    public void setPackageDesc(String packageDesc) {
        this.packageDesc = packageDesc;
    }
    
    public Double getOriginalPrice() {
        return originalPrice;
    }
    
    public void setOriginalPrice(Double originalPrice) {
        this.originalPrice = originalPrice;
    }
    
    public Double getCurrentPrice() {
        return currentPrice;
    }
    
    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }
    
    public Double getBargainAmount() {
        return bargainAmount;
    }
    
    public void setBargainAmount(Double bargainAmount) {
        this.bargainAmount = bargainAmount;
    }
    
    public Double getRequestedPrice() {
        return requestedPrice;
    }
    
    public void setRequestedPrice(Double requestedPrice) {
        this.requestedPrice = requestedPrice;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Boolean getNeedFeedback() {
        return needFeedback;
    }
    
    public void setNeedFeedback(Boolean needFeedback) {
        this.needFeedback = needFeedback;
    }
    
    public String getRebateRule() {
        return rebateRule;
    }
    
    public void setRebateRule(String rebateRule) {
        this.rebateRule = rebateRule;
    }
    
    public Boolean getFeedbackSubmitted() {
        return feedbackSubmitted;
    }
    
    public void setFeedbackSubmitted(Boolean feedbackSubmitted) {
        this.feedbackSubmitted = feedbackSubmitted;
    }
    
    public String getFeedbackStatus() {
        return feedbackStatus;
    }
    
    public void setFeedbackStatus(String feedbackStatus) {
        this.feedbackStatus = feedbackStatus;
    }
    
    public LocalDateTime getFeedbackTime() {
        return feedbackTime;
    }
    
    public void setFeedbackTime(LocalDateTime feedbackTime) {
        this.feedbackTime = feedbackTime;
    }
    
    public String getMerchantReplyNote() {
        return merchantReplyNote;
    }
    
    public void setMerchantReplyNote(String merchantReplyNote) {
        this.merchantReplyNote = merchantReplyNote;
    }
    
    public LocalDateTime getMerchantReplyTime() {
        return merchantReplyTime;
    }
    
    public void setMerchantReplyTime(LocalDateTime merchantReplyTime) {
        this.merchantReplyTime = merchantReplyTime;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getOrderTime() {
        return orderTime;
    }
    
    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public Double getActualPaidAmount() {
        return actualPaidAmount;
    }
    
    public void setActualPaidAmount(Double actualPaidAmount) {
        this.actualPaidAmount = actualPaidAmount;
    }
    
    public String getPaymentScreenshot() {
        return paymentScreenshot;
    }
    
    public void setPaymentScreenshot(String paymentScreenshot) {
        this.paymentScreenshot = paymentScreenshot;
    }
} 