package com.Tenxing.util;
import javax.mail.*;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class SendEmailUtil {
    // 发送邮件

    public static void sendMail(String subject, String conetent,String address,String host,String username,String password,String from) throws MessagingException {

        // 定义收件人
        InternetAddress to_address[] = new InternetAddress[1];
        try {
            to_address[0] = new InternetAddress(address);
        } catch (AddressException e) {
            e.printStackTrace();
        }

        // 获取系统属性
        Properties properties = System.getProperties();
        // 设置邮件服务器
        properties.setProperty("mail.smtp.host", host);
        properties.setProperty("mail.smtp.ssl.enable","true");
        properties.setProperty("mail.smtp.port","465");
        properties.put("mail.smtp.auth", "true");
        // 获取默认session对象
        Session session = Session.getDefaultInstance(properties, new Authenticator() {
            @Override
            public PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        // 定义头部字段及发邮件
        // 创建默认的MimeMessage对象
        MimeMessage message = new MimeMessage(session);
        // 设置发件人From 头部字段
        message.setFrom(new InternetAddress(from));
        // 设置收件人To 头部字段
        message.addRecipients(Message.RecipientType.TO, to_address);
        // 设置Subject 头部字段
        message.setSubject(subject);
        // 设置消息体
        message.setText(conetent);

        // 发送消息
        Transport.send(message);
        System.out.println("发送成功");
    }
}
