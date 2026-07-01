package cn.edu.zwu.shop.domain.admin.service;

import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.properties.ShopProperties;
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
public interface AdminUploadService {
    Map<String, String> uploadPicture(String type, MultipartFile file);
}
