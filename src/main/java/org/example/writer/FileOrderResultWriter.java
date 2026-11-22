package org.example.writer;

import java.io.*;
import java.math.BigDecimal;
import java.util.Map;

public class FileOrderResultWriter implements OrderResultWriter {
    private final File FILE;

    public FileOrderResultWriter(File file)  {
        this.FILE = file;
    }

    @Override
    public void write(Map<String, BigDecimal> orderTotals) throws IOException {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {

            for (Map.Entry<String, BigDecimal> entry : orderTotals.entrySet()) {
                String companyName = entry.getKey();
                BigDecimal orderCost = entry.getValue();
                bw.write(companyName);
                bw.write(" - ");
                bw.write(orderCost.toString());
                bw.newLine();
            }

        }
    }
}

