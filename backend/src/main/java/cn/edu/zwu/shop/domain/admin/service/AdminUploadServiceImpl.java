package cn.edu.zwu.shop.domain.admin.service;

import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.properties.ShopProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AdminUploadServiceImpl implements AdminUploadService {

    private static final Set<String> ALLOW_TYPES = Set.of(
            "admin_avatar",
            "category_picture",
            "goods_picture",
            "goods_album",
            "goods_description"
    );

    private static final Set<String> ALLOW_EXTS = Set.of(".jpg", ".jpeg", ".webp", ".png", ".gif");
    private static final long FILE_SIZE_LIMIT = 2L * 1024L * 1024L;
    private static final String FILE_SIZE_LIMIT_TEXT = "2MB";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");

    private final ShopProperties properties;
    private final MediaUrlResolver mediaUrlResolver;

    public AdminUploadServiceImpl(ShopProperties properties, MediaUrlResolver mediaUrlResolver) {
        this.properties = properties;
        this.mediaUrlResolver = mediaUrlResolver;
    }

    public Map<String, String> uploadPicture(String type, MultipartFile file) {
        if (!ALLOW_TYPES.contains(type)) {
            throw new BusinessException("type字段设置有误");
        }
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new BusinessException("文件上传失败");
        }

        String originalFilename = file.getOriginalFilename();
        String lowerCaseName = originalFilename.toLowerCase(Locale.ROOT);
        int extIndex = lowerCaseName.lastIndexOf('.');
        String extension = extIndex >= 0 ? lowerCaseName.substring(extIndex) : "";
        if (!ALLOW_EXTS.contains(extension)) {
            throw new BusinessException("文件上传失败，允许的文件扩展名为：.jpg|.jpeg|.webp|.png|.gif");
        }
        if (file.getSize() > FILE_SIZE_LIMIT) {
            throw new BusinessException("文件上传失败，允许的文件大小为：" + FILE_SIZE_LIMIT_TEXT);
        }

        String relativeSavePath = "static/uploads/" + type + "/" + YearMonth.now().format(DATE_FORMATTER) + "/" + UUID.randomUUID() + extension;
        Path targetPath = Paths.get(properties.getStorageRoot()).resolve(relativeSavePath);
        try {
            Files.createDirectories(targetPath.getParent());
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("文件保存失败");
        }
        if (!Files.exists(targetPath)) {
            throw new BusinessException("文件保存失败");
        }

        Map<String, String> data = new LinkedHashMap<>();
        data.put("url", mediaUrlResolver.toAbsolute(relativeSavePath));
        data.put("savepath", relativeSavePath);
        return data;
    }
}
