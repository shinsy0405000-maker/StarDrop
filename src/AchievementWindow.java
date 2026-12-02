import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;

/**
 * 업적 창: 업적마다 이름, 설명, 진행도 막대, 보상 스킨이 나온다.
 * 달성한 업적은 노란 테두리, 아직이면 흐리게 보인다.
 */
final class AchievementWindow {
    private AchievementWindow() { }

    static void open(Component parent, int[] progress) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, Lang.t("업적"), JDialog.ModalityType.APPLICATION_MODAL);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Ui.PANEL);
        body.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        body.add(SkinPicker.label(Lang.t("업적"), Ui.display(26, 0), Ui.INK));
        body.add(Box.createVerticalStrut(6));
        body.add(SkinPicker.label(Lang.f("달성 %d / %d", AchievementStore.doneCount(), Achievement.values().length) + "  ·  "
                + Lang.t("업적을 달성하면 보상 스킨이 열려요."), Ui.font(13, Font.PLAIN, false, 0), Ui.DIM));
        body.add(Box.createVerticalStrut(14));

        // 업적 목록 (길어서 스크롤)
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Ui.PANEL);
        for (Achievement a : Achievement.values()) {
            list.add(row(a, progress));
            list.add(Box.createVerticalStrut(8));
        }
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Ui.PANEL);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setBackground(Ui.PANEL);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setPreferredSize(new Dimension(560, 460));
        body.add(scroll);
        body.add(Box.createVerticalStrut(14));

        JPanel bottom = SkinPicker.row();
        bottom.add(Box.createHorizontalGlue());
        JButton close = SkinPicker.button(Lang.t("닫기"), false);
        close.addActionListener(e -> dialog.dispose());
        bottom.add(close);
        body.add(bottom);

        dialog.getContentPane().setBackground(Ui.PANEL);
        dialog.add(body, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    /** 업적 한 줄: [배지] 이름 / 설명 / 진행 막대 + 보상 스킨 미리보기 */
    private static JComponent row(Achievement a, int[] progress) {
        boolean done = AchievementStore.done(a);
        int now = AchievementStore.current(a, progress);

        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Ui.VOID);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(done ? Ui.AMBER : Ui.LINE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        card.add(new Badge(done), BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(SkinPicker.label(Lang.t(a.name), Ui.font(15, Font.BOLD, false, 0), done ? Ui.AMBER : Ui.INK));
        text.add(Box.createVerticalStrut(2));
        text.add(SkinPicker.label("<html>" + Lang.t(a.desc) + "</html>", Ui.font(13, Font.PLAIN, false, 0), Ui.SOFT_INK));
        text.add(Box.createVerticalStrut(6));
        text.add(new Bar(now, a.goal, done));
        card.add(text, BorderLayout.CENTER);

        // 보상 스킨
        Cosmetic reward = reward(a);
        if (reward != null) {
            JPanel right = new JPanel();
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
            right.setOpaque(false);
            JLabel pic = new JLabel(new ImageIcon(reward.preview(96, 42)));
            pic.setAlignmentX(Component.CENTER_ALIGNMENT);
            right.add(pic);
            right.add(Box.createVerticalStrut(2));
            JLabel name = SkinPicker.label(Lang.f("보상: %s", Lang.t(reward.title())), Ui.font(12, Font.PLAIN, false, 0), done ? Ui.MINT : Ui.DIM);
            name.setAlignmentX(Component.CENTER_ALIGNMENT);
            right.add(name);
            card.add(right, BorderLayout.EAST);
        }
        return card;
    }

    /** 이 업적을 달성하면 열리는 스킨 (없으면 null) */
    static Cosmetic reward(Achievement a) {
        for (Cosmetic[] kind : new Cosmetic[][]{Skin.values(), LauncherSkin.values(), GoalSkin.values()}) {
            for (Cosmetic c : kind) {
                if (c.unlock().kind == Unlock.Kind.ACHIEVEMENT && c.unlock().achievement == a) return c;
            }
        }
        return null;
    }

    /** 왼쪽 동그란 배지: 달성하면 노란 별, 아직이면 흐린 자물쇠 모양 */
    private static final class Badge extends JComponent {
        private static final long serialVersionUID = 1L;
        private final boolean done;

        Badge(boolean done) {
            this.done = done;
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double cx = getWidth() / 2.0, cy = getHeight() / 2.0, r = 19;
            g.setColor(done ? new Color(255, 198, 92, 40) : new Color(52, 56, 106, 90));
            g.fill(new java.awt.geom.Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(done ? Ui.AMBER : Ui.LINE);
            g.draw(new java.awt.geom.Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            if (done) {
                g.setColor(Ui.AMBER);
                g.fill(star(cx, cy, 11, 4.6));
            } else {
                g.setColor(Ui.DIM);
                g.setStroke(new BasicStroke(2f));
                g.draw(new java.awt.geom.Arc2D.Double(cx - 5.5, cy - 11, 11, 12, 0, 180, java.awt.geom.Arc2D.OPEN));
                g.fill(new RoundRectangle2D.Double(cx - 8, cy - 4, 16, 12, 3, 3));
            }
            g.dispose();
        }

        private static java.awt.geom.Path2D star(double cx, double cy, double outer, double inner) {
            java.awt.geom.Path2D p = new java.awt.geom.Path2D.Double();
            for (int i = 0; i < 10; i++) {
                double r = i % 2 == 0 ? outer : inner, ang = -Math.PI / 2 + i * Math.PI / 5;
                if (i == 0) p.moveTo(cx + Math.cos(ang) * r, cy + Math.sin(ang) * r);
                else p.lineTo(cx + Math.cos(ang) * r, cy + Math.sin(ang) * r);
            }
            p.closePath();
            return p;
        }
    }

    /** 진행 막대: "3 / 10" */
    private static final class Bar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final int now, goal;
        private final boolean done;

        Bar(int now, int goal, boolean done) {
            this.now = now;
            this.goal = goal;
            this.done = done;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(220, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font f = Ui.font(12, Font.PLAIN, true, 0);
            String label = now + " / " + goal;
            double textW = Ui.width(g, "000 / 000", f) + 10;           // 글자 칸을 늘 같은 폭으로 (막대 끝이 줄 맞게)
            double w = Math.max(40, getWidth() - textW), y = getHeight() / 2.0 - 3;
            g.setColor(new Color(52, 56, 106, 140));
            g.fill(new RoundRectangle2D.Double(0, y, w, 6, 6, 6));
            g.setColor(done ? Ui.AMBER : Ui.MINT);
            g.fill(new RoundRectangle2D.Double(0, y, w * Math.min(1, now / (double) goal), 6, 6, 6));
            Ui.text(g, label, getWidth() - Ui.width(g, label, f), Ui.baseline(g, f, 0, getHeight()), f, done ? Ui.AMBER : Ui.DIM);
            g.dispose();
        }
    }

    /** 게임과 어울리는 어두운 스크롤 막대 (화살표 버튼 없이 가는 손잡이만) */
    private static final class DarkScrollBar extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = Ui.LINE;
            trackColor = Ui.PANEL;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return empty(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return empty(); }

        private static JButton empty() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isThumbRollover() ? Ui.DIM : Ui.LINE);
            g.fill(new RoundRectangle2D.Double(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
            g.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            g.setColor(Ui.PANEL);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
}
