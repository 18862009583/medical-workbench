package com.shengde.init;

import com.shengde.entity.*;
import com.shengde.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProjectRepository projectRepo;
    private final CaseRepository caseRepo;
    private final MaterialRepository materialRepo;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    public DataInitializer(ProjectRepository projectRepo, CaseRepository caseRepo, MaterialRepository materialRepo) {
        this.projectRepo = projectRepo;
        this.caseRepo = caseRepo;
        this.materialRepo = materialRepo;
    }

    @Override
    public void run(String... args) {
        if (projectRepo.count() > 0 && caseRepo.count() > 0 && materialRepo.count() > 0) {
            log.info("Data already initialized, skipping.");
            return;
        }
        // If partial data exists (e.g., from a failed prior run), clean it up
        if (projectRepo.count() > 0) {
            log.info("Cleaning up partial data from previous failed run...");
            materialRepo.deleteAll();
            caseRepo.deleteAll();
            projectRepo.deleteAll();
        }
        log.info("Initializing demo data...");

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            // Find DEMO SET relative to the project root (parent of backend/)
            Path projectRoot = Paths.get(System.getProperty("user.dir"));
            // If running from backend/, go up one level
            if (projectRoot.endsWith("backend")) {
                projectRoot = projectRoot.getParent();
            }
            Path demoSetPath = projectRoot.resolve("DEMO SET");
            if (!Files.exists(demoSetPath)) {
                log.warn("DEMO SET not found at {}, current dir: {}", demoSetPath, System.getProperty("user.dir"));
                return;
            }
            log.info("Using DEMO SET at: {}", demoSetPath);

            Path stlDir = demoSetPath.resolve("stl");
            Path pngDir = demoSetPath.resolve("png");
            Path dcmDir = demoSetPath.resolve("dicom");

            // ── Project ──
            Project project = new Project();
            project.setName("TAVR-2026-张某某");
            project.setDescription("主动脉瓣置换术（TAVR）术前影像评估与手术方案规划。包含CT血管造影、心脏三维重建模型及关键解剖结构标记。");
            project.setStatus("ACTIVE");
            project = projectRepo.save(project);
            log.info("Created project: {}", project.getName());

            // ── Case 1 ──
            Case case1 = new Case();
            case1.setProjectId(project.getId());
            case1.setName("术前CTA评估");
            case1.setDescription("心脏CT血管造影，评估主动脉瓣环直径、钙化分布、冠脉开口高度及左室流出道形态。");
            case1.setStatus("IN_REVIEW");
            case1 = caseRepo.save(case1);

            // STL materials
            String[] stlFiles = {"aorta.stl", "CB.stl", "LA.stl", "LVOT.stl"};
            String[] stlNames = {"主动脉模型", "钙化灶模型", "左心房模型", "左室流出道模型"};
            String[] stlTags = {"关键参考,瓣环,主动脉", "关键参考,钙化", "参考,左心房", "参考,LVOT"};
            String[] stlNotes = {"瓣环平面清晰可见，主动脉根部直径约26mm", "钙化主要分布于瓣叶边缘，未见严重瓣环钙化",
                    "左心房大小正常，未见附壁血栓", "左室流出道形态正常，未见明显狭窄"};
            String[] stlConclusions = {
                    "瓣环直径26mm，推荐使用29mm瓣膜。注意冠脉开口高度（左冠14mm，右冠16mm），低风险冠脉阻塞。",
                    "钙化程度中等，主要位于瓣叶非交界区。术前无需特殊处理。",
                    "左心房形态正常，术中导管操作风险低。",
                    "LVOT直径22mm，室间隔厚度正常。血流动力学参数良好。"};

            for (int i = 0; i < stlFiles.length; i++) {
                Path src = stlDir.resolve(stlFiles[i]);
                if (!Files.exists(src)) { log.warn("File not found: {}", src); continue; }
                Path dst = copyFile(src, uploadPath);
                createMaterial(case1.getId(), MaterialType.STL, stlNames[i], dst.toString(),
                        Files.size(dst), "心脏CT三维重建分割", stlTags[i], stlNotes[i], stlConclusions[i]);
            }

            // PNG materials
            String[] pngTagsList = {"CT,轴位,主动脉瓣", "CT,冠状位,左心室", "重建,三维,主动脉根部", "超声,胸骨旁,长轴"};
            for (int i = 1; i <= 4; i++) {
                Path src = pngDir.resolve(String.format("sample_%02d.png", i));
                if (!Files.exists(src)) { log.warn("File not found: {}", src); continue; }
                Path dst = copyFile(src, uploadPath);
                createMaterial(case1.getId(), MaterialType.IMAGE,
                        String.format("心脏影像截图 %d", i), dst.toString(),
                        Files.size(dst), "医学影像截图", pngTagsList[i - 1], "", "");
            }

            // DICOM materials
            String[] dicomTagsList = {"CTA,主动脉瓣,序列101", "CTA,主动脉瓣,序列101", "MR,左心室,序列201"};
            String[] dicomNotesList = {"0.75mm薄层扫描，主动脉根部清晰", "连续切片第二帧", "心脏MR长轴位，LV功能评估"};
            for (int i = 1; i <= 3; i++) {
                Path src = dcmDir.resolve(String.format("sample_%02d.dcm", i));
                if (!Files.exists(src)) { log.warn("File not found: {}", src); continue; }
                Path dst = copyFile(src, uploadPath);
                createMaterial(case1.getId(), MaterialType.DICOM,
                        String.format("DICOM %s-%d", i <= 2 ? "CTA" : "MR", i),
                        dst.toString(), Files.size(dst),
                        "去标识化开源DICOM样本（心脏CT/MR）",
                        dicomTagsList[i - 1], dicomNotesList[i - 1], "");
            }

            // ── Case 2 ──
            Case case2 = new Case();
            case2.setProjectId(project.getId());
            case2.setName("术后随访评估");
            case2.setDescription("TAVR术后1个月随访，评估瓣膜位置、血流动力学及并发症。");
            case2.setStatus("DRAFT");
            case2 = caseRepo.save(case2);

            for (int i = 1; i <= 2; i++) {
                Path src = pngDir.resolve(String.format("sample_%02d.png", i));
                if (!Files.exists(src)) continue;
                Path dst = copyFile(src, uploadPath);
                createMaterial(case2.getId(), MaterialType.IMAGE,
                        String.format("术后随访影像 %d", i), dst.toString(),
                        Files.size(dst), "术后超声随访", "术后,随访,超声",
                        "瓣膜位置良好，未见瓣周漏", "术后恢复良好，瓣膜功能正常");
            }

            log.info("Demo data initialization complete: {} projects, {} cases, {} materials",
                    projectRepo.count(), caseRepo.count(), materialRepo.count());

        } catch (Exception e) {
            log.error("Failed to initialize demo data: {}", e.getMessage(), e);
        }
    }

    private Path copyFile(Path src, Path uploadDir) throws IOException {
        String name = src.getFileName().toString();
        Path dst = uploadDir.resolve("demo_" + name);
        if (!Files.exists(dst)) {
            Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
        }
        return dst;
    }

    private void createMaterial(Long caseId, MaterialType type, String name, String filePath,
                                 long fileSize, String source, String tags, String notes, String conclusion) {
        Material m = new Material();
        m.setCaseId(caseId);
        m.setType(type);
        m.setName(name);
        m.setFilePath(filePath);
        m.setFileSize(fileSize);
        m.setSource(source);
        m.setStatus(MaterialStatus.AVAILABLE);
        m.setTags(tags);
        m.setNotes(notes);
        m.setReviewConclusion(conclusion);
        materialRepo.save(m);
        log.info("  Material: {} ({} bytes, {})", name, fileSize, type);
    }
}
