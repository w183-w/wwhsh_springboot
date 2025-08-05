package demo.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bargain_requests")
public class BargainRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", unique = true, nullable = false)
    private String orderNo;

    @Column(name = "bargain_activity_id", nullable = false)
    private Long bargainActivityId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "user_phone")
    private String userPhone;

    @Column(name = "bargain_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal bargainAmount;

    @Column(name = "original_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentPrice;

    @Column(name = "requested_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal requestedPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BargainStatus status = BargainStatus.PENDING;

    @Column(name = "bargain_time")
    private LocalDateTime bargainTime;

    @Column(name = "merchant_reply_time")
    private LocalDateTime merchantReplyTime;

    @Column(name = "merchant_reply_note")
    private String merchantReplyNote;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 关联的砍价活动信息（非数据库字段）
    @Transient
    private String shopName;
    
    @Transient
    private String packageName;
    
    @Transient
    private String packageDesc;

    public enum BargainStatus {
        PENDING("等待商家回复"),
        ACCEPTED("砍价成功"),
        REJECTED("砍价失败");

        private final String displayName;

        BargainStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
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

    public Long getBargainActivityId() {
        return bargainActivityId;
    }

    public void setBargainActivityId(Long bargainActivityId) {
        this.bargainActivityId = bargainActivityId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public BigDecimal getBargainAmount() {
        return bargainAmount;
    }

    public void setBargainAmount(BigDecimal bargainAmount) {
        this.bargainAmount = bargainAmount;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public BigDecimal getRequestedPrice() {
        return requestedPrice;
    }

    public void setRequestedPrice(BigDecimal requestedPrice) {
        this.requestedPrice = requestedPrice;
    }

    public BargainStatus getStatus() {
        return status;
    }

    public void setStatus(BargainStatus status) {
        this.status = status;
    }

    public LocalDateTime getBargainTime() {
        return bargainTime;
    }

    public void setBargainTime(LocalDateTime bargainTime) {
        this.bargainTime = bargainTime;
    }

    public LocalDateTime getMerchantReplyTime() {
        return merchantReplyTime;
    }

    public void setMerchantReplyTime(LocalDateTime merchantReplyTime) {
        this.merchantReplyTime = merchantReplyTime;
    }

    public String getMerchantReplyNote() {
        return merchantReplyNote;
    }

    public void setMerchantReplyNote(String merchantReplyNote) {
        this.merchantReplyNote = merchantReplyNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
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
} 