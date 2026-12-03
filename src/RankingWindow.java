import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

/**
 * 무한 배달 랭킹 창 (처음 화면의 "랭킹" 버튼).
 * 이 컴퓨터에서 세운 기록 상위 10개를 보여 준다. 기록은 EndlessRecords 가 저장한다.
 */
final class RankingWindow {
    private RankingWindow() { }

    static void open(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, Lang.t("랭킹"), JDialog.ModalityType.APPLICATION_MODAL);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Ui.PANEL);
        body.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        body.add(SkinPicker.label(Lang.t("무한 배달 랭킹"), Ui.display(26, 0), Ui.INK));
        body.add(Box.createVerticalStrut(6));
        body.add(SkinPicker.label("<html>" + Lang.t("목숨 3개로 몇 구역을 연속으로 배달하는지 겨뤄요. 점수가 같으면 별을 더 모은 판이 위예요.") + "</html>",
                Ui.font(13, Font.PLAIN, false, 0), Ui.DIM));
        body.add(Box.createVerticalStrut(16));

        // 표: 순위 / 연속 배달 / 별 / 날짜
        List<EndlessRecords.Entry> top = EndlessRecords.top();
        JPanel table = new JPanel(new GridLayout(0, 4, 0, 0));
        table.setBackground(Ui.VOID);
        table.setAlignmentX(Component.LEFT_ALIGNMENT);
        table.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Ui.LINE), BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        Font head = Ui.font(12, Font.PLAIN, false, 0.1f), cell = Ui.font(15, Font.PLAIN, true, 0);
        for (String h : new String[]{Lang.t("순위"), Lang.t("연속 배달"), Lang.t("별"), Lang.t("날짜")}) table.add(cell(h, head, Ui.DIM));
        if (top.isEmpty()) {
            table.add(cell(Lang.t("아직 기록이 없어요."), Ui.font(14, Font.PLAIN, false, 0), Ui.DIM));
            for (int i = 0; i < 3; i++) table.add(cell("", cell, Ui.DIM));
        }
        for (int i = 0; i < top.size(); i++) {
            EndlessRecords.Entry e = top.get(i);
            Color c = i == 0 ? Ui.AMBER : Ui.INK;
            table.add(cell(String.valueOf(i + 1), cell, c));
            table.add(cell(Lang.f("%d회", e.score), cell, c));
            table.add(cell("★ " + e.stars, cell, i == 0 ? Ui.AMBER : Ui.SOFT_INK));
            table.add(cell(EndlessRecords.date(e.time), Ui.font(13, Font.PLAIN, true, 0), Ui.DIM));
        }
        body.add(table);
        body.add(Box.createVerticalStrut(16));

        JPanel bottom = SkinPicker.row();
        bottom.add(Box.createHorizontalGlue());
        JButton play = SkinPicker.button(Lang.t("무한 배달 시작"), true);
        JButton close = SkinPicker.button(Lang.t("닫기"), false);
        bottom.add(play);
        bottom.add(Box.createHorizontalStrut(8));
        bottom.add(close);
        body.add(bottom);

        boolean[] start = {false};
        play.addActionListener(e -> {
            start[0] = true;
            dialog.dispose();
        });
        close.addActionListener(e -> dialog.dispose());

        dialog.getContentPane().setBackground(Ui.PANEL);
        dialog.add(body, BorderLayout.CENTER);
        dialog.pack();
        dialog.setSize(Math.max(480, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);                   // 창이 닫힐 때까지 여기서 기다린다
        if (start[0] && parent instanceof GameState game) game.startEndless();
    }

    private static JLabel cell(String text, Font font, Color color) {
        JLabel l = SkinPicker.label(text, font, color);
        l.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        l.setPreferredSize(new Dimension(90, 30));
        return l;
    }
}
