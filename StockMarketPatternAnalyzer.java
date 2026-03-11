import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class StockMarketPatternAnalyzer extends JFrame implements ActionListener{

    JComboBox<String> datasetBox;
    JButton loadBtn, analyzeBtn, predictBtn, clearBtn;

    JEditorPane output;

    JLabel title;

    ArrayList<Integer> years = new ArrayList<>();
    ArrayList<Double> prices = new ArrayList<>();

    public StockMarketPatternAnalyzer(){

        setTitle("Stock Market Pattern Analyzer");
        setSize(1100,650);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setBackground(new Color(20,30,120));

        title = new JLabel("   STOCK MARKET PATTERN ANALYZER   ");
        title.setForeground(Color.YELLOW);
        title.setFont(new Font("Verdana",Font.BOLD,28));

        top.add(title);

        add(top,BorderLayout.NORTH);

        new ScrollThread().start();

        output = new JEditorPane();
        output.setContentType("text/html");
        output.setEditable(false);
        output.setBackground(new Color(245,245,255));

        add(new JScrollPane(output),BorderLayout.CENTER);

        JPanel bottom = new JPanel();

        // Only Tesla and Alphabet
        datasetBox = new JComboBox<>(new String[]{"Tesla","Alphabet"});

        loadBtn = new JButton("Load Dataset");
        analyzeBtn = new JButton("Analyze Pattern");
        predictBtn = new JButton("Predict");
        clearBtn = new JButton("Clear");

        bottom.add(new JLabel("Dataset"));
        bottom.add(datasetBox);
        bottom.add(loadBtn);
        bottom.add(analyzeBtn);
        bottom.add(predictBtn);
        bottom.add(clearBtn);

        add(bottom,BorderLayout.SOUTH);

        loadBtn.addActionListener(this);
        analyzeBtn.addActionListener(this);
        predictBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e){

        if(e.getSource()==loadBtn)
            loadDataset();

        if(e.getSource()==analyzeBtn)
            analyze();

        if(e.getSource()==predictBtn)
            predict();

        if(e.getSource()==clearBtn)
            output.setText("");
    }

    void loadDataset(){

        try{

            String file="";

            if(datasetBox.getSelectedItem().equals("Tesla"))
                file="tesla.csv";
            else
                file="alphabet.csv";

            BufferedReader br = new BufferedReader(new FileReader(file));

            HashMap<Integer, ArrayList<Double>> yearlyPrices = new HashMap<>();

            String line;

            br.readLine(); // skip header

            while((line = br.readLine()) != null){

                if(line.trim().equals(""))
                    continue;

                String data[] = line.split(",");

                if(data.length < 5)
                    continue;

                try{

                    String date = data[0].trim();

                    int year = Integer.parseInt(date.substring(0,4));

                    double closePrice = Double.parseDouble(data[4].trim());

                    if(!yearlyPrices.containsKey(year))
                        yearlyPrices.put(year,new ArrayList<>());

                    yearlyPrices.get(year).add(closePrice);

                }
                catch(Exception e){
                    continue;
                }
            }

            br.close();

            years.clear();
            prices.clear();

            ArrayList<Integer> sortedYears = new ArrayList<>(yearlyPrices.keySet());
            Collections.sort(sortedYears);

            for(int y : sortedYears){

                ArrayList<Double> list = yearlyPrices.get(y);

                double sum = 0;

                for(double p : list)
                    sum += p;

                double avg = sum / list.size();

                years.add(y);
                prices.add(avg);
            }

            output.setText("<html><h2 style='color:green;'>Dataset Loaded Successfully</h2></html>");

        }
        catch(Exception e){

            output.setText("<html><h2 style='color:red;'>Dataset Loading Error</h2></html>");
        }
    }

    void analyze(){

        if(prices.size()==0){
            output.setText("Load dataset first.");
            return;
        }

        double support = Collections.min(prices);
        double resistance = Collections.max(prices);

        double first = prices.get(0);
        double last = prices.get(prices.size()-1);

        String trend;

        if(last > first)
            trend = "UPWARD TREND";
        else
            trend = "DOWNWARD TREND";

        String text =
        "<html>" +
        "<h2 style='color:#1a237e;'>STOCK ANALYSIS</h2>" +

        "<b style='color:#2e7d32;'>SUPPORT LEVEL :</b> "
        + String.format("%.2f",support) + " USD<br><br>" +

        "<b style='color:#c62828;'>RESISTANCE LEVEL :</b> "
        + String.format("%.2f",resistance) + " USD<br><br>" +

        "<b style='color:#6a1b9a;'>OVERALL TREND :</b> "
        + trend +

        "</html>";

        output.setText(text);

        new GraphFrame();
    }

    void predict(){

        if(prices.size()==0){
            output.setText("Load dataset first.");
            return;
        }

        double avg = 0;

        for(double p : prices)
            avg += p;

        avg /= prices.size();

        double lastPrice = prices.get(prices.size()-1);

        double predictedPrice;

        String trend;

        if(lastPrice > avg){
            trend = "UPWARD (BUY)";
            predictedPrice = lastPrice * 1.08;
        }
        else{
            trend = "DOWNWARD (SELL)";
            predictedPrice = lastPrice * 0.95;
        }

        String text =
        "<html>" +
        "<h2 style='color:darkblue;'>STOCK PREDICTION - 2026</h2>" +

        "<b>Last Recorded Price :</b> "
        + String.format("%.2f", lastPrice) + " USD<br><br>" +

        "<b>Average Historical Price :</b> "
        + String.format("%.2f", avg) + " USD<br><br>" +

        "<b style='color:green;'>Current Year Trend :</b> "
        + trend + "<br><br>" +

        "<b style='color:red;'>Predicted Price for 2026 :</b> "
        + String.format("%.2f", predictedPrice) + " USD" +

        "</html>";

        output.setText(text);
    }

    class ScrollThread extends Thread{

        String text="   STOCK MARKET PATTERN ANALYZER   ";

        public void run(){

            while(true){

                text=text.substring(1)+text.charAt(0);

                title.setText(text);

                try{
                    Thread.sleep(150);
                }
                catch(Exception e){}
            }
        }
    }

    class GraphFrame extends JFrame{

        GraphFrame(){

            setTitle("Stock Graph");
            setSize(900,500);

            add(new GraphPanel());

            setVisible(true);
        }
    }

    class GraphPanel extends JPanel{

        protected void paintComponent(Graphics g){

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D)g;

            int width = getWidth();
            int height = getHeight();

            int margin = 80;

            int graphWidth = width - 2*margin;
            int graphHeight = height - 2*margin;

            double maxPrice = Collections.max(prices);
            double minPrice = Collections.min(prices);

            g2.setColor(Color.white);
            g2.fillRect(0,0,width,height);

            g2.setColor(new Color(230,230,230));

            for(int i=0;i<=10;i++){

                int x = margin + i*graphWidth/10;
                g2.drawLine(x,margin,x,height-margin);

                int y = margin + i*graphHeight/10;
                g2.drawLine(margin,y,width-margin,y);
            }

            g2.setColor(Color.black);
            g2.setStroke(new BasicStroke(2));

            g2.drawLine(margin,height-margin,width-margin,height-margin);
            g2.drawLine(margin,margin,margin,height-margin);

            g2.drawString("Price (USD)", margin-30, margin-20);
            g2.drawString("Year", width/2, height-25);

            for(int i=0;i<=10;i++){

                double price = minPrice + (maxPrice-minPrice)*i/10;

                int y = height - margin - i*graphHeight/10;

                g2.drawString(String.format("%.0f",price), margin-50, y+5);
            }

            int prevX=0;
            int prevY=0;

            int step = Math.max(1, prices.size()/20);

            for(int i=0;i<prices.size();i++){

                int x = margin + i*graphWidth/(prices.size()-1);

                int y = height - margin -
                        (int)((prices.get(i)-minPrice)/(maxPrice-minPrice)*graphHeight);

                if(i>0){

                    if(prices.get(i) > prices.get(i-1))
                        g2.setColor(new Color(0,170,0));
                    else
                        g2.setColor(Color.RED);

                    g2.setStroke(new BasicStroke(3));
                    g2.drawLine(prevX,prevY,x,y);
                }

                prevX = x;
                prevY = y;

                if(i % step == 0){
                    g2.setColor(Color.black);
                    g2.drawString(String.valueOf(years.get(i)),x-10,height-margin+20);
                }
            }
        }
    }

    public static void main(String args[]){

        new StockMarketPatternAnalyzer();
    }
}