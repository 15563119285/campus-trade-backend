package com.suyuanbo.campus.dto;

public class ProductQuery {

    private Long page = 1L;
    private Long size = 10L;
    private String keyword;
    private Long categoryId;
    private Integer status;

    public Long getPage() { return page == null || page < 1 ? 1L : page; }
    public void setPage(Long page) { this.page = page; }
    public Long getSize() { return size == null || size < 1 ? 10L : Math.min(size, 50); }
    public void setSize(Long size) { this.size = size; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
