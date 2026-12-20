import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class HalamanRiwayat extends HalamanUtama {
    private static final String[] KOLOM = {"Waktu", "Kategori", "Level", "Skor", "Benar", "Durasi", "Status"};

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JButton btnMuat = UITheme.createSecondaryButton("Muat Ulang");
    private int nomorMuat;

    public HalamanRiwayat(Main main) {
        super(main);
        setLayout(new GridBagLayout());
        add(buatKonten());
        btnMuat.addActionListener(e -> muat());
    }

    private JPanel buatKonten() {
        JPanel kartu = buatKartu();
        kartu.setPreferredSize(new Dimension(860, 560));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        JLabel judul = new JLabel("Riwayat Kuis");
        UITheme.styleTitle(judul);
        kepala.add(judul, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton btnMenu = UITheme.createSecondaryButton("Menu");
        btnMenu.addActionListener(e -> main.tampilkan(Main.MENU));
        aksi.add(btnMuat);
        aksi.add(btnMenu);
        kepala.add(aksi, BorderLayout.EAST);
        kartu.add(kepala, BorderLayout.NORTH);

        aturTabel();
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(new LineBorder(UITheme.SLATE_BLUE, 1, true));
        gulir.getViewport().setBackground(UITheme.DARK_NAVY);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        kartu.add(gulir, BorderLayout.CENTER);

        kartu.add(lblPesan, BorderLayout.SOUTH);
        return kartu;
    }

    private void aturTabel() {
        tabel.setFont(UITheme.FONT_BODY);
        tabel.setForeground(UITheme.TEXT_PRIMARY);
        tabel.setBackground(UITheme.DARK_NAVY);
        tabel.setGridColor(UITheme.SLATE_BLUE);
        tabel.setSelectionBackground(UITheme.SLATE_BLUE);
        tabel.setSelectionForeground(UITheme.TEXT_PRIMARY);
        tabel.setRowHeight(32);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabel.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = tabel.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean pilih, boolean fokus, int baris, int kolom) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        t, nilai, pilih, fokus, baris, kolom);
                label.setFont(UITheme.FONT_BODY_BOLD);
                label.setForeground(UITheme.TEXT_PRIMARY);
                label.setBackground(UITheme.SLATE_BLUE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(8, 8, 8, 8));
                return label;
            }
        });

        DefaultTableCellRenderer isi = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean pilih, boolean fokus, int baris, int kolom) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        t, nilai, pilih, false, baris, kolom);
                label.setBorder(new EmptyBorder(0, 8, 0, 8));
                label.setForeground(UITheme.TEXT_PRIMARY);
                if (kolom == 6 && "Waktu habis".equals(nilai)) {
                    label.setForeground(UITheme.WARNING);
                }
                return label;
            }
        };
        for (int i = 0; i < KOLOM.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(isi);
        }
        int[] lebar = {150, 110, 50, 50, 60, 70, 100};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    @Override
    public void saatDitampilkan() {
        muat();
    }

    private void muat() {
        nomorMuat++;
        btnMuat.setEnabled(false);
        tampilkanPesan("Memuat riwayat...", false);
        new MuatRiwayatThread(this, nomorMuat, main.getUserId()).start();
    }

    void tampilkan(int nomor, List<QuizDAO.Riwayat> daftar, String galat) {
        if (nomor != nomorMuat) {
            return;
        }
        btnMuat.setEnabled(true);
        model.setRowCount(0);
        if (galat != null) {
            tampilkanPesan(galat, true);
            return;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (QuizDAO.Riwayat r : daftar) {
            model.addRow(new Object[]{
                r.waktu() == null ? "-" : format.format(r.waktu()),
                r.kategori(),
                r.level(),
                r.skor(),
                r.benar() + "/" + r.totalSoal(),
                String.format("%d:%02d", r.durasiDetik() / 60, r.durasiDetik() % 60),
                "TIME_UP".equals(r.status()) ? "Waktu habis" : "Selesai"
            });
        }
        tampilkanPesan(daftar.isEmpty() ? "Belum ada riwayat kuis." : daftar.size() + " sesi terakhir", false);
    }


    private static class MuatRiwayatThread extends Thread {
        private final HalamanRiwayat halaman;
        private final int nomor;
        private final int userId;

        MuatRiwayatThread(HalamanRiwayat halaman, int nomor, int userId) {
            super("muat-riwayat");
            this.halaman = halaman;
            this.nomor = nomor;
            this.userId = userId;
            setDaemon(true);
        }

        @Override
        public void run() {
            List<QuizDAO.Riwayat> daftar = null;
            String galat = null;
            try {
                daftar = new QuizDAO().ambilRiwayat(userId);
            } catch (SQLException e) {
                galat = "Tidak dapat memuat riwayat. Pastikan MySQL aktif.";
            }
            List<QuizDAO.Riwayat> hasil = daftar;
            String pesan = galat;
            SwingUtilities.invokeLater(() -> halaman.tampilkan(nomor, hasil, pesan));
        }
    }
}
