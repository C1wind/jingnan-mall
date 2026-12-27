package com.jingnan.web.form;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台商品新增 / 编辑表单。
 */
public class ProductForm {

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotBlank(message = "请输入商品名称")
    @Size(max = 80, message = "商品名称最多 80 个字符")
    private String name;

    @Size(max = 120, message = "副标题最多 120 个字符")
    private String subtitle;

    @Size(max = 2000, message = "商品描述最多 2000 个字符")
    private String description;

    @NotNull(message = "请输入售价")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    @DecimalMax(value = "99999999.99", message = "售价不能超过 99999999.99")
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "划线价必须大于 0")
    @DecimalMax(value = "99999999.99", message = "划线价不能超过 99999999.99")
    private BigDecimal originalPrice;

    @NotNull(message = "请输入库存")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 999999, message = "库存不能超过 999999")
    private Integer stock;

    @Size(max = 500, message = "图片地址过长")
    private String imageUrl;

    @Size(max = 20, message = "角标最多 20 个字符")
    private String badge;

    @NotBlank(message = "请选择状态")
    @Pattern(regexp = "ON_SALE|OFF_SHELF", message = "商品状态不合法")
    private String status = "ON_SALE";

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
