package demo.model;

import javax.persistence.*;

@Entity
@Table(name = "shop")
public class Shop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column
    private String name;
    
    @Column
    private String description;
    
    @Column
    private String imageUrl;
    
    @Column
    private String platform;
    
    @Column
    private String rebateRule;
    
    @Column
    private Boolean needFeedback;
    
    @Column
    private Integer quota;
    
    @Column
    private String address; // 店铺地址

    @Column
    private Boolean highRebate; // 是否高返现

    @Column
    private Boolean bigBrand; // 是否大牌

    @Column
    private String types; // 多选类型（如“早餐,正餐,夜宵”）

    @Column
    private String activityType; // 活动类型（单选）

    @Column
    private Double latitude; // 纬度

    @Column
    private Double longitude; // 经度
    
    @Column
    private String serviceType; // 服务类型：外卖上门/到店团购
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Merchant merchant;
    
    // 构造函数
    public Shop() {}
    
    // Getter 和 Setter
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getPlatform() {
        return platform;
    }
    
    public void setPlatform(String platform) {
        this.platform = platform;
    }
    
    public String getRebateRule() {
        return rebateRule;
    }
    
    public void setRebateRule(String rebateRule) {
        this.rebateRule = rebateRule;
    }
    
    public Boolean getNeedFeedback() {
        return needFeedback;
    }
    
    public void setNeedFeedback(Boolean needFeedback) {
        this.needFeedback = needFeedback;
    }
    
    public Integer getQuota() {
        return quota;
    }
    
    public void setQuota(Integer quota) {
        this.quota = quota;
    }
    
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public Boolean getHighRebate() {
        return highRebate;
    }
    public void setHighRebate(Boolean highRebate) {
        this.highRebate = highRebate;
    }
    public Boolean getBigBrand() {
        return bigBrand;
    }
    public void setBigBrand(Boolean bigBrand) {
        this.bigBrand = bigBrand;
    }
    public String getTypes() {
        return types;
    }
    public void setTypes(String types) {
        this.types = types;
    }
    public String getActivityType() {
        return activityType;
    }
    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
    public Double getLatitude() {
        return latitude;
    }
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    public Double getLongitude() {
        return longitude;
    }
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public String getServiceType() {
        return serviceType;
    }
    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }
    
    public Merchant getMerchant() {
        return merchant;
    }
    
    public void setMerchant(Merchant merchant) {
        this.merchant = merchant;
    }
} 