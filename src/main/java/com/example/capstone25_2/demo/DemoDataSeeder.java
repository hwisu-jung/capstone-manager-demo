package com.example.capstone25_2.demo;

import com.example.capstone25_2.chat.ChatMessage;
import com.example.capstone25_2.chat.ChatRepository;
import com.example.capstone25_2.deliverable.Deliverable;
import com.example.capstone25_2.deliverable.DeliverableRepository;
import com.example.capstone25_2.ganttTask.GanttTask;
import com.example.capstone25_2.ganttTask.GanttTaskRepository;
import com.example.capstone25_2.meeting.MeetingService;
import com.example.capstone25_2.meeting.dto.MeetingCreateRequestDto;
import com.example.capstone25_2.memo.Memo;
import com.example.capstone25_2.memo.MemoRepository;
import com.example.capstone25_2.memo.dto.AddMemoRequest;
import com.example.capstone25_2.notification.Notification;
import com.example.capstone25_2.notification.NotificationRepository;
import com.example.capstone25_2.project.Project;
import com.example.capstone25_2.project.ProjectService;
import com.example.capstone25_2.project.dto.AddProjectRequest;
import com.example.capstone25_2.task.Task;
import com.example.capstone25_2.task.TaskRepository;
import com.example.capstone25_2.user.User;
import com.example.capstone25_2.user.UserRepository;
import com.example.capstone25_2.user.UserService;
import com.example.capstone25_2.user.dto.UserSignupRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 데모 프로필 전용 시드 데이터.
 * 실제 서비스 코드는 건드리지 않고, 기존 서비스/리포지토리를 그대로 호출해
 * 면접관이 로그인 직후 둘러볼 수 있는 계정·프로젝트·업무·메모·산출물·회의록·채팅·알림을 채운다.
 *
 * 데모 계정: demo / demo1234  (팀원 계정: demo2, demo3 / 같은 비밀번호)
 */
@Slf4j
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    private static final String DEMO_PW = "demo1234";

    private final UserService userService;
    private final UserRepository userRepository;
    private final ProjectService projectService;
    private final TaskRepository taskRepository;
    private final GanttTaskRepository ganttTaskRepository;
    private final MemoRepository memoRepository;
    private final DeliverableRepository deliverableRepository;
    private final MeetingService meetingService;
    private final ChatRepository chatRepository;
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.findById("demo").isPresent()) {
            log.info("[demo] 시드 데이터가 이미 있습니다. 건너뜁니다.");
            return;
        }

        // 1. 사용자 3명 (로그인 비밀번호는 원본 코드와 동일하게 평문 저장 방식)
        User demo = signup("demo", "김민준", "민준", "demo@capstone.local",
                "팀 리더 · 백엔드", "Spring Boot 백엔드와 DB 설계 담당",
                "https://github.com/mk8048/Sanhak_CapstoneDesign");
        User seoyeon = signup("demo2", "이서연", "서연", "seoyeon@capstone.local",
                "프론트엔드", "Thymeleaf 화면과 UX 담당", null);
        User jihoon = signup("demo3", "박지훈", "지훈", "jihoon@capstone.local",
                "DB · API 연동", "GitHub API 연동과 ERD 설계 담당", null);

        LocalDate today = LocalDate.now();

        // 2. 프로젝트 2개
        AddProjectRequest mainReq = new AddProjectRequest();
        mainReq.setProjectName("캡스톤 매니저 – 팀 프로젝트 관리 서비스");
        mainReq.setDescription("산출물·일정·기여도·이슈·메모를 한 곳에서 관리하는 팀 프로젝트 협업 서비스입니다. "
                + "왼쪽 메뉴에서 업무, 메모, 산출물, 회의록, GitHub 커밋, 실시간 채팅을 차례로 확인해 보세요.");
        mainReq.setDeadline(today.plusDays(18));
        Project main = projectService.save("demo", mainReq);
        Long mainId = main.getProjectId();
        projectService.inviteMember(mainId, "demo", "demo2");
        projectService.inviteMember(mainId, "demo", "demo3");

        AddProjectRequest sideReq = new AddProjectRequest();
        sideReq.setProjectName("AI 헬스케어 대시보드");
        sideReq.setDescription("보건빅데이터 마이크로전공 팀 프로젝트: 건강검진 데이터로 위험군을 분류하는 대시보드입니다.");
        sideReq.setDeadline(today.plusDays(45));
        Project side = projectService.save("demo2", sideReq);
        Long sideId = side.getProjectId();
        projectService.inviteMember(sideId, "demo2", "demo");

        // 3. 업무(To-do) – 진행률 표시용
        saveTask(mainId, "요구사항 정의서 작성", "팀원 역할과 기능 우선순위 정리", today.minusDays(21), today.minusDays(14), "김민준", true);
        saveTask(mainId, "ERD 설계 및 테이블 생성", "users, projects, project_members, tasks, memos", today.minusDays(16), today.minusDays(9), "박지훈", true);
        saveTask(mainId, "로그인·회원가입 화면 구현", "세션 기반 로그인, 마이페이지 수정", today.minusDays(14), today.minusDays(5), "이서연", true);
        saveTask(mainId, "메모 캔버스 드래그 앤 드롭", "메모 위치 저장, 색상 변경", today.minusDays(6), today.plusDays(4), "이서연", false);
        saveTask(mainId, "GitHub 커밋 차트 연동", "GitHub REST API로 팀원별 커밋 수 집계", today.minusDays(2), today.plusDays(8), "박지훈", false);
        saveTask(mainId, "중간 발표 자료 준비", "시연 시나리오와 아키텍처 다이어그램", today.plusDays(2), today.plusDays(12), "김민준", false);

        saveTask(sideId, "건강검진 데이터 정제", "결측치·이상치 처리", today.minusDays(10), today.minusDays(2), "이서연", true);
        saveTask(sideId, "위험군 분류 모델 학습", "로지스틱 회귀 기준선 모델", today.minusDays(1), today.plusDays(10), "김민준", false);

        // 4. 간트 차트 일정
        saveGantt(mainId, "요구사항 분석", today.minusDays(21), today.minusDays(14), demo.getPkId(), 100);
        saveGantt(mainId, "설계(DB·화면)", today.minusDays(16), today.minusDays(8), jihoon.getPkId(), 100);
        saveGantt(mainId, "기능 구현", today.minusDays(10), today.plusDays(7), seoyeon.getPkId(), 65);
        saveGantt(mainId, "통합 테스트·발표", today.plusDays(8), today.plusDays(18), demo.getPkId(), 0);

        // 5. 메모 (캔버스 + 리스트)
        saveMemo(mainId, "demo", "핵심 기능: 산출물 관리, 기여도(커밋) 확인, 메모 캔버스, 실시간 채팅", 60, 80, "#FFF3B0");
        saveMemo(mainId, "demo2", "UI는 화면마다 파란 포인트 컬러(#007bff)로 통일하기", 360, 140, "#D6EAF8");
        saveMemo(mainId, "demo3", "GitHub API는 토큰 없이 시간당 60회 제한 → 데모에서는 충분", 120, 300, "#D5F5E3");
        saveMemo(mainId, "demo", "발표 시연 순서: 로그인 → 프로젝트 → 업무 → 메모 → 채팅 → 커밋 차트", 420, 360, "#FADBD8");

        // 6. 산출물
        saveDeliverable("요구사항 정의서.pdf", "기능 목록과 팀원 역할 분담", "https://example.com/docs/requirements", "김민준", today.minusDays(18));
        saveDeliverable("ERD 다이어그램.png", "users / projects / project_members / tasks / memos 테이블 관계", "https://example.com/docs/erd", "박지훈", today.minusDays(12));
        saveDeliverable("중간 발표 슬라이드.pptx", "아키텍처와 시연 화면 스크린샷", "https://example.com/docs/mid-presentation", "이서연", today.minusDays(3));

        // 7. 회의록
        MeetingCreateRequestDto m1 = new MeetingCreateRequestDto();
        m1.setTitle("1차 주간 회의");
        m1.setSummary("역할 분담 확정, ERD 초안 검토");
        m1.setContent("일시: 1주차 금요일\n참석: 김민준, 이서연, 박지훈\n결정 사항: 백엔드 김민준·박지훈, 프론트 이서연. 메모 기능은 캔버스 방식으로 진행.");
        meetingService.createMeeting(m1);

        MeetingCreateRequestDto m2 = new MeetingCreateRequestDto();
        m2.setTitle("중간 점검 회의");
        m2.setSummary("로그인·업무·메모 기능 완료, GitHub 연동 일정 조정");
        m2.setContent("일시: 3주차 수요일\n참석: 전체\n진행 현황: 로그인, 프로젝트, 업무 관리 완료. GitHub 커밋 차트는 API 연동 중.\n다음 주까지 WebSocket 채팅과 알림 기능 점검.");
        meetingService.createMeeting(m2);

        // 8. 실시간 채팅 초기 메시지 (어제 날짜로 시간차를 두어 실제 대화처럼 보이게)
        LocalDateTime chatTime = LocalDateTime.now().minusDays(1).withHour(10).withMinute(12).withSecond(0).withNano(0);
        chatRepository.save(new ChatMessage("요구사항 정의서 초안 정리했어요. 기능 목록이랑 팀원 역할 확인 부탁드립니다.", "김민준", null, chatTime));
        chatRepository.save(new ChatMessage("확인했어요. 화면은 로그인 → 업무 → 메모 → 채팅 순서로 시연하면 되겠네요.", "이서연", null, chatTime.plusMinutes(4)));
        chatRepository.save(new ChatMessage("API 명세는 회의록에 정리해서 올려 둘게요. ERD 기준으로 맞췄습니다.", "박지훈", null, chatTime.plusMinutes(7)));
        chatRepository.save(new ChatMessage("채팅도 WebSocket으로 붙였으니 여기서 바로 테스트해 보시죠.", "김민준", null, chatTime.plusMinutes(10)));
        chatRepository.save(new ChatMessage("채팅 테스트 문제없이 잘 되네요. 메시지도 바로 들어와요!", "이서연", null, chatTime.plusMinutes(12)));
        chatRepository.save(new ChatMessage("데모 일정은 다음 주 수요일 오후 2시로 잡겠습니다. 발표 자료는 전날까지 맞춰요.", "박지훈", null, chatTime.plusMinutes(15)));

        // 9. 알림 (데모 계정 기준 읽지 않은 알림)
        notificationRepository.save(Notification.of(demo,
                "새로운 메모가 추가되었습니다: 발표 시연 순서: 로그인 → 프로젝트 → 업무 → 메모 → 채팅 → 커밋 차트",
                Notification.NotificationType.MEMO_CREATED, "/memo"));
        notificationRepository.save(Notification.of(demo,
                "프로젝트 '캡스톤 매니저 – 팀 프로젝트 관리 서비스'의 마감 기한이 18일 남았습니다!",
                Notification.NotificationType.PROJECT_DEADLINE_IMMINENT, "/projects/" + mainId + "/main"));
        notificationRepository.save(Notification.of(demo,
                "회의록 '중간 점검 회의'가 등록되었습니다.",
                Notification.NotificationType.MEMO_UPDATED, "/meeting/test"));
        notificationRepository.save(Notification.of(seoyeon,
                "새로운 메모가 추가되었습니다: 핵심 기능: 산출물 관리, 기여도(커밋) 확인, 메모 캔버스, 실시간 채팅",
                Notification.NotificationType.MEMO_CREATED, "/memo"));

        log.info("[demo] 시드 데이터 생성 완료: demo / {} (프로젝트 {}개, 업무 {}건)", DEMO_PW,
                mainId + ", " + sideId, taskRepository.count());
    }

    private User signup(String id, String name, String nickname, String email, String job, String purpose, String githubUrl) {
        UserSignupRequestDto dto = new UserSignupRequestDto();
        dto.setId(id);
        dto.setPassword(DEMO_PW);
        dto.setPasswordConfirm(DEMO_PW);
        dto.setName(name);
        dto.setEmail(email);
        dto.setNickname(nickname);
        dto.setJob(job);
        dto.setPurpose(purpose);
        dto.setLocation("서울 노원구");
        dto.setPhone("010-0000-0000");
        dto.setGithubUrl(githubUrl);
        return userService.signup(dto);
    }

    private void saveTask(Long projectId, String title, String description,
                          LocalDate start, LocalDate end, String assignee, boolean completed) {
        taskRepository.save(Task.builder()
                .projectId(projectId)
                .title(title)
                .description(description)
                .startDate(start)
                .endDate(end)
                .assignee(assignee)
                .isCompleted(completed)
                .build());
    }

    private void saveGantt(Long projectId, String name, LocalDate start, LocalDate end, Long assignedTo, int progress) {
        GanttTask g = new GanttTask();
        g.setProjectId(projectId);
        g.setName(name);
        g.setStartDate(start);
        g.setEndDate(end);
        g.setAssignedTo(assignedTo);
        g.setProgress(progress);
        ganttTaskRepository.save(g);
    }

    private void saveMemo(Long projectId, String authorId, String content, int x, int y, String color) {
        AddMemoRequest req = new AddMemoRequest();
        req.setProjectId(projectId);
        req.setAuthorId(authorId);
        req.setContent(content);
        req.setX_pos(x);
        req.setY_pos(y);
        req.setColor(color);
        memoRepository.save(Memo.from(req));
    }

    private void saveDeliverable(String name, String description, String fileUrl, String uploader, LocalDate date) {
        deliverableRepository.save(new Deliverable(name, description, fileUrl, uploader, date.atTime(10, 0)));
    }
}
