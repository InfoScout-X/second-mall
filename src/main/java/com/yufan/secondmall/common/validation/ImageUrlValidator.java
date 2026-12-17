package com.yufan.secondmall.common.validation;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

/**
 * 图片地址校验器。校验 1 至 9 张图片，每项为具有文件路径的 HTTPS 地址，
 * 主机须与调用方传入的域名完全匹配（忽略大小写），不接受用户信息、非默认端口、
 * 相对路径、空元素及格式错误；保留带签名查询参数的链接，不进行联网。
 */
public final class ImageUrlValidator {

    private ImageUrlValidator() {
    }

    private static final int MIN_IMAGES = 1;
    private static final int MAX_IMAGES = 9;
    private static final int HTTPS_PORT = 443;

    /**
     * 校验图片 URL 列表。
     *
     * @param urls         图片地址列表，1 至 9 项
     * @param platformHost 允许的主机域名（忽略大小写）
     * @return 全部合法返回 true，否则返回 false
     */
    public static boolean isValid(List<String> urls, String platformHost) {
        if (urls == null || platformHost == null || platformHost.isBlank()) {
            return false;
        }
        int size = urls.size();
        if (size < MIN_IMAGES || size > MAX_IMAGES) {
            return false;
        }
        for (String url : urls) {
            if (!isValidUrl(url, platformHost)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidUrl(String url, String platformHost) {
        if (url == null || url.isBlank()) {
            return false;
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            return false;
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        if (uri.getUserInfo() != null) {
            return false;
        }
        int port = uri.getPort();
        if (port != -1 && port != HTTPS_PORT) {
            return false;
        }
        String host = uri.getHost();
        if (host == null || !host.equalsIgnoreCase(platformHost)) {
            return false;
        }
        // 解码路径必须带有非空末段（文件名），不能以 / 结尾或以 . / .. 为末段；
        // 仅依据路径判定，查询参数不能代替文件名。
        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            return false;
        }
        String lastSegment = path.substring(path.lastIndexOf('/') + 1);
        return !lastSegment.isEmpty() && !".".equals(lastSegment) && !"..".equals(lastSegment);
    }
}
