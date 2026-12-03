package com.ruoyi.common.utils.file;

import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 安全文件上传工具类。
 */
public final class SafeFileUploadUtils
{
    private static final Pattern SAFE_DIRECTORY_NAME = Pattern.compile("[\\p{L}\\p{N}_-]+");

    private SafeFileUploadUtils()
    {
    }

    public static Path resolveUploadRoot(String configuredPath)
    {
        if (configuredPath == null || configuredPath.trim().isEmpty())
        {
            throw new IllegalArgumentException("上传根目录不能为空");
        }
        Path root = Paths.get(configuredPath);
        if (!root.isAbsolute())
        {
            root = Paths.get(System.getProperty("user.dir")).resolve(root);
        }
        return root.toAbsolutePath().normalize();
    }

    public static boolean isSafeDirectoryName(String value)
    {
        return value != null && SAFE_DIRECTORY_NAME.matcher(value).matches();
    }

    public static String getAllowedExtension(String originalFilename, String[] allowedExtensions)
    {
        if (originalFilename == null || originalFilename.trim().isEmpty())
        {
            throw new IllegalArgumentException("上传文件名不能为空");
        }
        if (allowedExtensions == null || allowedExtensions.length == 0)
        {
            throw new IllegalArgumentException("上传扩展名白名单不能为空");
        }
        String extension = FilenameUtils.getExtension(originalFilename);
        for (String allowed : allowedExtensions)
        {
            if (allowed.equalsIgnoreCase(extension))
            {
                return extension.toLowerCase(Locale.ROOT);
            }
        }
        throw new IllegalArgumentException("上传文件类型不合法");
    }

    public static Path upload(MultipartFile file, Path uploadRoot, String directory, String[] allowedExtensions)
            throws IOException
    {
        if (file == null || file.isEmpty())
        {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        String safeDirectory = directory == null ? "" : directory;
        if (!safeDirectory.isEmpty() && !isSafeDirectoryName(safeDirectory))
        {
            throw new IllegalArgumentException("上传目录标识不合法");
        }
        String extension = getAllowedExtension(file.getOriginalFilename(), allowedExtensions);
        if (uploadRoot == null)
        {
            throw new IllegalArgumentException("上传根目录不能为空");
        }

        Path root = uploadRoot.toAbsolutePath().normalize();
        Files.createDirectories(root);
        Path canonicalRoot = root.toFile().getCanonicalFile().toPath();
        String fileName = UUID.randomUUID().toString() + "." + extension;
        Path target = canonicalRoot.resolve(safeDirectory).resolve(fileName).normalize();
        if (!target.startsWith(canonicalRoot))
        {
            throw new IllegalArgumentException("上传路径不合法");
        }

        Files.createDirectories(target.getParent());
        Path canonicalParent = target.getParent().toFile().getCanonicalFile().toPath();
        Path canonicalTarget = canonicalParent.resolve(target.getFileName()).normalize();
        if (!canonicalTarget.startsWith(canonicalRoot))
        {
            throw new IllegalArgumentException("上传路径不合法");
        }
        file.transferTo(canonicalTarget.toFile());
        return canonicalTarget;
    }
}
