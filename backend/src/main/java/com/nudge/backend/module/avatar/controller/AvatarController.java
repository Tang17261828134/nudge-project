package com.nudge.backend.module.avatar.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.avatar.entity.AvatarImage;
import com.nudge.backend.module.avatar.mapper.AvatarImageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api/v1/avatar")
@RequiredArgsConstructor
public class AvatarController {

    private final AvatarImageMapper avatarImageMapper;
    private final Set<Long> defaultIds = new HashSet<>();

    @PostConstruct
    public void seedDefaults() {
        List<AvatarImage> existing = avatarImageMapper.findAll();
        if (!existing.isEmpty()) {
            for (AvatarImage img : existing) defaultIds.add(img.getId());
            return;
        }
        log.info("加载DiceBear默认头像...");
        String[][] dicebear = {
            {"avataaars","user1"},{"avataaars","user2"},{"avataaars","user3"},{"avataaars","user4"},
            {"avataaars","user5"},{"avataaars","user6"},{"avataaars","user7"},{"avataaars","user8"},
            {"identicon","user1"},{"identicon","user2"},{"identicon","user3"},{"identicon","user4"},
        };
        String[][] fallback = {
            {"#4F46E5","A"},{"#059669","B"},{"#DC2626","C"},{"#D97706","D"},
            {"#7C3AED","E"},{"#0891B2","F"},{"#DB2777","G"},{"#2563EB","H"},
            {"#65A30D","I"},{"#EA580C","J"},{"#9333EA","K"},{"#0D9488","L"},
        };
        int ok = 0;
        org.springframework.web.client.RestTemplate rt = new org.springframework.web.client.RestTemplate();
        for (int i = 0; i < dicebear.length; i++) {
            String uri = null;
            try {
                String url = "https://api.dicebear.com/7.x/" + dicebear[i][0] + "/png?seed=" + dicebear[i][1];
                byte[] bytes = rt.getForEntity(url, byte[].class).getBody();
                if (bytes != null && bytes.length > 0) {
                    uri = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
                    ok++;
                }
            } catch (Exception ignored) {}
            if (uri == null) uri = generateLocal(i);
            AvatarImage img = new AvatarImage();
            img.setDataUri(uri);
            avatarImageMapper.insert(img);
            defaultIds.add(img.getId());
        }
        log.info("默认头像入库: DiceBear {}/12", ok);
    }

    private String generate(String hex, String letter) {
        // Not used anymore — kept for compatibility
        return "";
    }

    private String generateLocal(int idx) {
        try {
            BufferedImage bi = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = bi.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            String[][] palettes = {
                {"#4F46E5","#818CF8"},{"#059669","#34D399"},{"#DC2626","#F87171"},{"#D97706","#FBBF24"},
                {"#7C3AED","#A78BFA"},{"#0891B2","#22D3EE"},{"#DB2777","#F472B6"},{"#2563EB","#60A5FA"},
                {"#65A30D","#A3E635"},{"#EA580C","#FB923C"},{"#9333EA","#C084FC"},{"#0D9488","#2DD4BF"},
            };
            Color c1 = Color.decode(palettes[idx][0]);
            Color c2 = Color.decode(palettes[idx][1]);

            // Different pattern per avatar
            switch (idx % 6) {
                case 0: // Diagonal split
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    int[] xs = {0, 120, 0}; int[] ys = {0, 120, 120};
                    g.setColor(c2); g.fillPolygon(xs, ys, 3);
                    break;
                case 1: // Rounded rect
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    g.setColor(c2); g.fillRoundRect(10, 10, 100, 100, 30, 30);
                    break;
                case 2: // Circle
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    g.setColor(c2); g.fillOval(15, 15, 90, 90);
                    break;
                case 3: // Horizontal stripes
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    g.setColor(c2);
                    for (int y = 5; y < 120; y += 20) g.fillRect(0, y, 120, 10);
                    break;
                case 4: // Diamond
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    int[] dxs = {60, 110, 60, 10}; int[] dys = {10, 60, 110, 60};
                    g.setColor(c2); g.fillPolygon(dxs, dys, 4);
                    break;
                case 5: // Two circles
                    g.setColor(c1); g.fillRect(0, 0, 120, 120);
                    g.setColor(c2); g.fillOval(5, 25, 55, 55);
                    g.setColor(c2.brighter()); g.fillOval(60, 40, 55, 55);
                    break;
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 44));
            FontMetrics fm = g.getFontMetrics();
            String text = String.valueOf((char)('A' + idx));
            g.drawString(text, (120 - fm.stringWidth(text)) / 2, (120 - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bi, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) { return ""; }
    }

    @GetMapping("/defaults")
    public R<List<AvatarImage>> getAvatars() {
        return R.ok(avatarImageMapper.findAll());
    }

    public boolean isDefault(Long id) { return defaultIds.contains(id); }
}
