package org.example.ordersystem.common.util;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class MenuImagePathResolver {
    private static final String LEGACY_TRANSPARENT_DATA_URI =
            "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII=";

    private static final Map<String, String> CATEGORY_ICON_MAP;
    private static final Map<String, String> PRODUCT_IMAGE_MAP;
    private static final String DEFAULT_PRODUCT_IMAGE = "/static/menu/menulist/gbyd.png";
    private static final String DEFAULT_CATEGORY_ICON = "/static/menu/menutab/cwmlf.png";
    private static final String DEFAULT_USER_AVATAR = "/static/avatar/default-user.svg";
    private static final String DEFAULT_ADMIN_AVATAR = "/static/avatar/default-admin.svg";
    private static final String DEFAULT_STORE_LOGO = "/static/menu/menutab/cwmlf.png";
    private static final String DEFAULT_BANNER_IMAGE = "/static/menu/menulist/yxrs.png";
    private static final String DEFAULT_CAMPAIGN_COVER = "/static/menu/menulist/tclj.png";
    private static final String DEFAULT_POINTS_PRODUCT_IMAGE = "/static/menu/menulist/jjrs.png";
    private static final String DEFAULT_MEMBER_CARD_BG = "/static/menu/menulist/hsqz.png";
    private static final String DEFAULT_PRIVILEGE_ICON = "/static/menu/menutab/jcxc.png";

    static {
        Map<String, String> categoryMap = new HashMap<>();
        categoryMap.put("川味麻辣风", "/static/menu/menutab/cwmlf.png");
        categoryMap.put("家常小炒", "/static/menu/menutab/jcxc.png");
        categoryMap.put("时蔬素菜", "/static/menu/menutab/sssc.png");
        categoryMap.put("汤品 主食", "/static/menu/menutab/tpzs.png");
        CATEGORY_ICON_MAP = Collections.unmodifiableMap(categoryMap);

        Map<String, String> productMap = new HashMap<>();
        productMap.put("干煸芸豆", "/static/menu/menulist/gbyd.png");
        productMap.put("麻婆豆腐", "/static/menu/menulist/mpdf.png");
        productMap.put("鱼香肉丝", "/static/menu/menulist/yxrs.png");
        productMap.put("糖醋里脊", "/static/menu/menulist/tclj.png");
        productMap.put("京酱肉丝", "/static/menu/menulist/jjrs.png");
        productMap.put("回锅肉", "/static/menu/menulist/hgr.png");
        productMap.put("酸辣土豆丝", "/static/menu/menulist/sltds.png");
        productMap.put("西红柿炒鸡蛋", "/static/menu/menulist/xhscjd.png");
        productMap.put("红烧茄子", "/static/menu/menulist/hsqz.png");
        productMap.put("米饭", "/static/menu/menulist/mf.png");
        productMap.put("馒头", "/static/menu/menulist/mt.png");
        productMap.put("酸辣汤", "/static/menu/menulist/slt.png");
        productMap.put("疙瘩汤", "/static/menu/menulist/gdt.png");
        PRODUCT_IMAGE_MAP = Collections.unmodifiableMap(productMap);
    }

    public String resolveCategoryIcon(String categoryName, String rawIcon) {
        if (!shouldReplace(rawIcon)) {
            return rawIcon;
        }
        return CATEGORY_ICON_MAP.getOrDefault(categoryName, DEFAULT_CATEGORY_ICON);
    }

    public String resolveProductImage(String productName, String rawImage) {
        if (!shouldReplace(rawImage)) {
            return rawImage;
        }
        return PRODUCT_IMAGE_MAP.getOrDefault(productName, DEFAULT_PRODUCT_IMAGE);
    }

    public String resolveUserAvatar(String rawAvatar) {
        if (!shouldReplace(rawAvatar) && !isLegacyMenuAvatar(rawAvatar)) {
            return rawAvatar;
        }
        return DEFAULT_USER_AVATAR;
    }

    public String resolveAdminAvatar(String rawAvatar) {
        if (!shouldReplace(rawAvatar) && !isLegacyMenuAvatar(rawAvatar)) {
            return rawAvatar;
        }
        return DEFAULT_ADMIN_AVATAR;
    }

    public String resolveStoreLogo(String rawLogo) {
        return shouldReplace(rawLogo) ? DEFAULT_STORE_LOGO : rawLogo;
    }

    public String resolveBannerImage(String rawImage) {
        return shouldReplace(rawImage) ? DEFAULT_BANNER_IMAGE : rawImage;
    }

    public String resolveCampaignCover(String rawImage) {
        return shouldReplace(rawImage) ? DEFAULT_CAMPAIGN_COVER : rawImage;
    }

    public String resolvePointsProductImage(String rawImage) {
        return shouldReplace(rawImage) ? DEFAULT_POINTS_PRODUCT_IMAGE : rawImage;
    }

    public String resolveMemberCardBg(String rawImage) {
        return shouldReplace(rawImage) ? DEFAULT_MEMBER_CARD_BG : rawImage;
    }

    public String resolvePrivilegeIcon(String rawImage) {
        return shouldReplace(rawImage) ? DEFAULT_PRIVILEGE_ICON : rawImage;
    }

    public String defaultProductImage() {
        return DEFAULT_PRODUCT_IMAGE;
    }

    public String defaultCategoryIcon() {
        return DEFAULT_CATEGORY_ICON;
    }

    public String defaultUserAvatar() {
        return DEFAULT_USER_AVATAR;
    }

    public String defaultAdminAvatar() {
        return DEFAULT_ADMIN_AVATAR;
    }

    public String defaultStoreLogo() {
        return DEFAULT_STORE_LOGO;
    }

    public String defaultBannerImage() {
        return DEFAULT_BANNER_IMAGE;
    }

    public String defaultCampaignCover() {
        return DEFAULT_CAMPAIGN_COVER;
    }

    public String defaultPointsProductImage() {
        return DEFAULT_POINTS_PRODUCT_IMAGE;
    }

    public String defaultMemberCardBg() {
        return DEFAULT_MEMBER_CARD_BG;
    }

    public String defaultPrivilegeIcon() {
        return DEFAULT_PRIVILEGE_ICON;
    }

    private boolean shouldReplace(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return true;
        }
        String value = raw.trim();
        if (LEGACY_TRANSPARENT_DATA_URI.equals(value)) {
            return true;
        }
        return (value.startsWith("data:image/svg+xml") && value.contains("NO IMAGE"))
                || value.contains("your-domain.com");
    }

    private boolean isLegacyMenuAvatar(String raw) {
        if (raw == null) return false;
        String value = raw.trim();
        if (value.isEmpty()) return false;
        return value.startsWith("/static/menu/")
                || value.startsWith("static/menu/")
                || value.startsWith("/menu/")
                || value.startsWith("menu/");
    }
}
