package com.example.Resume_Analyzer;

import org.apache.tika.Tika;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("api/resume")
@CrossOrigin("*")
public class ResumeController {

    private final ChatClient chatClient;
    private final Tika tika=new Tika();

    public ResumeController(OpenAiChatModel openAiChatModel){
        this.chatClient=ChatClient.create(openAiChatModel);
    }

    @PostMapping("analyze")
    public Map<String,Object> analyzer(@RequestParam("file") MultipartFile file) throws Exception{
        //extract text
        String content = tika.parseToString(file.getInputStream());
        String prompt= """
                Analyze this resume text:
                %s
                1.Rate Overall Resume Quality (1-100)
                2.Suggest 3 improvements
                3.Extract kay Skills
                Reply in structured json format
                """.formatted(content);
        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        return Map.of("analyze",aiResponse);

    }

    @PostMapping("ats-check")
    public Map<String,Object> analyzeATS(@RequestParam("file") MultipartFile file,
                                         @RequestParam("jd") String jobDescription)
                                          throws Exception {
        String resumeText = tika.parseToString(file.getInputStream());
        String prompt = """
                You are an expert resume analyzer. Compare the resume and job description.
                
                ----
                %s
                ----
                Job Description:
                %s
                ----
                
                Analyze and return structured JSON With:
                1."ats score" (0-100)
                2."matches keywords" list
                3."missing keywords" list
                4."Give ATS analysis Summery sort paragraph"
                
                keep response strictly valid JSON.
              
                """.formatted(resumeText,jobDescription);
        String aiResponse=chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        return Map.of("analyzeATS", aiResponse);

    }
}
