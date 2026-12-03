package com.ruoyi.common.utils.file;

import org.apache.commons.io.FilenameUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafeFileUploadUtilsTest
{
    private static final String[] ALLOWED_EXTENSIONS = {"pdf", "docx", "png"};

    @TempDir
    Path tempDir;

    @Test
    void shouldOnlyAcceptSafeDirectoryIdentifiers()
    {
        assertTrue(SafeFileUploadUtils.isSafeDirectoryName("college_1"));
        assertTrue(SafeFileUploadUtils.isSafeDirectoryName("建筑工程学院"));
        assertFalse(SafeFileUploadUtils.isSafeDirectoryName(".."));
        assertFalse(SafeFileUploadUtils.isSafeDirectoryName("../other"));
        assertFalse(SafeFileUploadUtils.isSafeDirectoryName("a/b"));
        assertFalse(SafeFileUploadUtils.isSafeDirectoryName("a\\b"));
    }

    @Test
    void shouldNormalizeAllowedExtensionAndRejectUnknownTypes()
    {
        assertEquals("pdf", SafeFileUploadUtils.getAllowedExtension("report.PDF", ALLOWED_EXTENSIONS));
        assertThrows(IllegalArgumentException.class,
                () -> SafeFileUploadUtils.getAllowedExtension("payload.exe", ALLOWED_EXTENSIONS));
        assertThrows(IllegalArgumentException.class,
                () -> SafeFileUploadUtils.getAllowedExtension("README", ALLOWED_EXTENSIONS));
    }

    @Test
    void shouldStoreUuidFilenameInsideUploadRoot() throws Exception
    {
        Path root = tempDir.resolve("upload");
        MockMultipartFile file = new MockMultipartFile(
                "file", "../../original.pdf", "application/pdf", "content".getBytes(StandardCharsets.UTF_8));

        Path uploaded = SafeFileUploadUtils.upload(file, root, "college_1", ALLOWED_EXTENSIONS);

        assertTrue(uploaded.startsWith(root.toAbsolutePath().normalize()));
        assertEquals("college_1", uploaded.getParent().getFileName().toString());
        assertEquals("pdf", FilenameUtils.getExtension(uploaded.getFileName().toString()));
        assertEquals(uploaded.getFileName().toString().substring(0, 36), UUID.fromString(
                uploaded.getFileName().toString().substring(0, 36)).toString());
        assertFalse(uploaded.getFileName().toString().contains("original"));
        assertEquals("content", new String(Files.readAllBytes(uploaded), StandardCharsets.UTF_8));
    }

    @Test
    void shouldRejectDirectoryTraversalBeforeWriting()
    {
        Path root = tempDir.resolve("upload");
        MockMultipartFile file = new MockMultipartFile(
                "file", "original.pdf", "application/pdf", "content".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class,
                () -> SafeFileUploadUtils.upload(file, root, "../outside", ALLOWED_EXTENSIONS));
        assertFalse(Files.exists(tempDir.resolve("outside")));
    }
}
