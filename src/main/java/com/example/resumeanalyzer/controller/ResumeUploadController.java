package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.service.GroqService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ResumeUploadController {

    @Autowired
    private GroqService groqService;

    @PostMapping("/upload")
    public String uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription) {

        try {

            // 📄 Extract text from PDF
            PDDocument document = PDDocument.load(file.getInputStream());
            PDFTextStripper stripper = new PDFTextStripper();
            String resumeText = stripper.getText(document);
            document.close();

            // 🧹 Clean text
            resumeText = resumeText.replace("\r", " ")
                    .replace("\n", " ")
                    .replace("\"", " ");

            jobDescription = jobDescription.replace("\r", " ")
                    .replace("\n", " ")
                    .replace("\"", " ");

            // ✂ Limit size (important for API)
            if (resumeText.length() > 2000) {
                resumeText = resumeText.substring(0, 2000);
            }

            // 🧠 Prompt for Gemini
            String prompt =
                    "Analyze the resume against the job description and also evaluate writing quality. "
                            + "Respond ONLY in this format: "
                            + "Match Score: <number>/100. "
                            + "Matched Skills: <comma separated>. "
                            + "Missing Skills: <comma separated>. "
                            + "Recommended Skills to Learn: <comma separated>. "
                            + "Grammar Issues: <short list>. "
                            + "Spelling Errors: <list>. "
                            + "Resume Improvement Suggestions: <short suggestions>. "
                            + "Resume: " + resumeText
                            + " Job Description: " + jobDescription;

            // 🤖 Call Gemini
            String aiResponse = groqService.analyzeResume(prompt);

            // 🎨 Format output (like your old UI)
            return "<html><body style='font-family:Arial;background:#f4f6f8;text-align:center;padding:40px;'>"
                    + "<div style='background:white;padding:30px;border-radius:10px;width:600px;margin:auto;box-shadow:0 5px 20px rgba(0,0,0,0.2);'>"
                    + "<h2>AI Resume Analysis</h2>"
                    + "<p style='text-align:left;'>" + aiResponse + "</p>"
                    + "<br><br><a href='/analyze.html'>Analyze Another Resume</a>"
                    + "</div></body></html>";

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Error: " + e.getMessage();
        }
    }
}