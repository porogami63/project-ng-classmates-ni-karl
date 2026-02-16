import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

// Simple date picker dialog to minimize input errors
public class DatePickerDialog extends JDialog {

    private String selectedDate; // formatted as yyyy-MM-dd

    public DatePickerDialog(Window owner) {
        super(owner, "Select Date", ModalityType.APPLICATION_MODAL);

        setLayout(new BorderLayout(5, 5));
        setSize(260, 140);
        setLocationRelativeTo(owner);

        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner dateSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        add(dateSpinner, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = new JButton("Cancel");
        JButton ok = new JButton("OK");

        cancel.addActionListener(e -> {
            selectedDate = null;
            dispose();
        });

        ok.addActionListener(e -> {
            Date date = (Date) dateSpinner.getValue();
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
            selectedDate = fmt.format(date);
            dispose();
        });

        buttons.add(cancel);
        buttons.add(ok);
        add(buttons, BorderLayout.SOUTH);
    }

    public String getSelectedDate() {
        return selectedDate;
    }
}

