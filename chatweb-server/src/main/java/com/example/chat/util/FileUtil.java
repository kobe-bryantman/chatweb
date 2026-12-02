// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/util/FileUtil.java
// 作用：处理"文件上传到服务器本地磁盘"这件事，并返回可访问的相对 URL。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   文件上传的数据流：
//     前端 <input type=file> / el-upload 选中文件 -> 用 multipart/form-data 格式
//     通过 HTTP 发给后端 -> Spring 把文件封装成 MultipartFile 对象 -> 我们调用
//     transferTo() 把它写到服务器磁盘 -> 把"相对路径"存进数据库。
//
//   为什么文件存磁盘、数据库只存路径？
//     数据库适合存结构化数据，不适合存二进制大文件；文件放磁盘，数据库存 /uploads/music/xxx.mp3
//     这种相对路径，前端用 <audio src="/uploads/music/xxx.mp3"> 即可访问。
//
//   安全要点（防止路径穿越/恶意文件）：
//     1) 白名单校验扩展名：不是允许的类型直接拒绝；
//     2) 用 UUID 重命名：杜绝用户上传 "../../xxx" 这种路径穿越，也避免中文名乱码；
//     3) 校验文件大小：防止上传超大文件撑爆磁盘。
// ============================================================================
package com.example.chat.util;

import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class FileUtil {

    /** 上传根目录，从 application.yml 的 app.upload-dir 读取 */
    @Value("${app.upload-dir}")
    private String uploadDir;

    /**
     * 保存文件到指定子目录（avatar 或 music），返回数据库里存的相对 URL。
     *
     * @param file        前端传来的文件
     * @param subDir      子目录名："avatar" 或 "music"
     * @param allowedExts 允许的扩展名集合（不含点，小写），如 {"jpg","png","mp3"}
     * @param maxSize     允许的最大字节数
     * @return 相对 URL，如 /uploads/avatar/uuid.png
     */
    public String saveFile(MultipartFile file, String subDir, Set<String> allowedExts, long maxSize) {
        // 1) 空文件校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要上传的文件");
        }
        // 2) 大小校验（后端也要校验，不能只靠前端）
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件过大，超过限制");
        }
        // 3) 扩展名白名单校验：取原始文件名最后一个 . 后面的部分，转小写再比对
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.lastIndexOf('.') >= 0) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        }
        if (!allowedExts.contains(ext)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的文件格式：" + ext);
        }

        try {
            // 4) 生成新文件名：UUID 保证唯一，扩展名保留，避免中文/特殊字符带来的乱码和穿越
            String newName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            // 5) 目标目录：uploadDir/subDir/，不存在则自动创建（mkdirs 会递归创建父目录）
            Path dir = Paths.get(uploadDir, subDir);
            Files.createDirectories(dir);
            // 6) 把内存中的文件流写入磁盘
            File dest = dir.resolve(newName).toFile();
            file.transferTo(dest.getAbsoluteFile());
            // 7) 返回相对 URL，注意正斜杠（前端和 URL 都用正斜杠，跨平台不报错）
            return "/uploads/" + subDir + "/" + newName;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("文件保存失败，请重试");
        }
    }
}
