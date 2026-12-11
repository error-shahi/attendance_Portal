package com.bcet.attendance.service;

import com.bcet.attendance.model.*;
import com.bcet.attendance.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class AttendanceService {
    private final StudentRepository studentRepo;
    private final AttendanceRepository attendanceRepo;

    public AttendanceService(StudentRepository studentRepo, AttendanceRepository attendanceRepo) {
        this.studentRepo = studentRepo;
        this.attendanceRepo = attendanceRepo;
    }

    @PostConstruct
    public void seedDatabase() {
        if (studentRepo.count() > 0) return;

        List<Student> students = List.of(
            // SECTION A (Sl. 1 - 53)
            new Student("A", 1, "242001001", "12500124001", "241250110001 of 2024-25", "AAHLADITA VERMA"),
            new Student("A", 2, "242002002", "12500124002", "241250110002 of 2024-25", "AARYAN KUMAR"),
            new Student("A", 3, "242003003", "12500124003", "241250110003 of 2024-25", "AARYAN LAL DAS"),
            new Student("A", 4, "242004004", "12500124004", "241250110004 of 2024-25", "AASHISH PANDEY"),
            new Student("A", 5, "242005006", "12500124005", "241250110005 of 2024-25", "ABHIJEET KUMAR MISHRA"),
            new Student("A", 6, "242162208", "12500124006", "241250110006 of 2024-25", "ABHIMANYU SINGH"),
            new Student("A", 7, "242006007", "12500124007", "241250110007 of 2024-25", "ABHINAV ANAND"),
            new Student("A", 8, "242008009", "12500124008", "241250110009 of 2024-25", "ABHISHEK RAJ"),
            new Student("A", 9, "242009010", "12500124009", "241250110010 of 2024-25", "ADARSH NAYAN"),
            new Student("A", 10, "242010011", "12500124010", "241250110011 of 2024-25", "ADITYA"),
            new Student("A", 11, "242011012", "12500124011", "241250110012 of 2024-25", "ADITYA KUMAR"),
            new Student("A", 12, "242012013", "12500124012", "241250110013 of 2024-25", "ADITYA KUMAR SINGH"),
            new Student("A", 13, "242013015", "12500124013", "241250110014 of 2024-25", "ADITYA PRAKASH"),
            new Student("A", 14, "242019025", "12500124014", "241250110020 of 2024-25", "ANAND KUMAR"),
            new Student("A", 15, "242020026", "12500124015", "241250110021 of 2024-25", "ANAND KUMAR JHA"),
            new Student("A", 16, "242158205", "12500124016", "241250110024 of 2024-25", "ANJALI KUMARI"),
            new Student("A", 17, "242023029", "12500124017", "241250110025 of 2024-25", "ANKIT KUMAR JHA"),
            new Student("A", 18, "242024030", "12500124018", "241250110026 of 2024-25", "ANSHU KUMAR"),
            new Student("A", 19, "242025031", "12500124019", "241250110027 of 2024-25", "ANUBHAV RANJAN"),
            new Student("A", 20, "242026032", "12500124020", "241250110028 of 2024-25", "ANUMITA KHAN"),
            new Student("A", 21, "242016021", "12500124021", "241250110017 of 2024-25", "AKASH NAYAN"),
            new Student("A", 22, "242017023", "12500124022", "241250110018 of 2024-25", "AKSHAY SHANDILYA"),
            new Student("A", 23, "242035044", "12500124023", "241250110036 of 2024-25", "ARYAN SINGH"),
            new Student("A", 24, "242041051", "12500124024", "241250110039 of 2024-25", "AYUSH KUMAR(S/O SANJAY KUMAR)"),
            new Student("A", 25, "242044054", "12500124025", "241250110044 of 2024-25", "BEAUTY KUMARI"),
            new Student("A", 26, "242161207", "12500124026", "241250110041 of 2024-25", "AYUSH NARAYAN"),
            new Student("A", 27, "242042052", "12500124027", "241250110042 of 2024-25", "AYUSH RAJ(S/O ALOK KUMAR)"),
            new Student("A", 28, "242050061", "12500124028", "241250110048 of 2024-25", "CHANDAN KUMAR(S/O MUNNA YADAV)"),
            new Student("A", 29, "242053064", "12500124029", "241250110052 of 2024-25", "DEBANJAN DUTTA(S/o U.K. Dutta)"),
            new Student("A", 30, "242049060", "12500124030", "241250110050 of 2024-25", "CHANDAN KUMAR SINGH"),
            new Student("A", 31, "242060072", "12500124031", "241250110061 of 2024-25", "DILSHAD NAWAZ"),
            new Student("A", 32, "242064077", "12500124032", "241250110064 of 2024-25", "GIRIDHAR MISHRA"),
            new Student("A", 33, "242065078", "12500124033", "241250110065 of 2024-25", "GOPAL KRISHNA"),
            new Student("A", 34, "242155203", "12500124034", "241250110067 of 2024-25", "HARSH RAJ"),
            new Student("A", 35, "242067081", "12500124035", "241250110068 of 2024-25", "IRSHAD ALAM"),
            new Student("A", 36, "242071086", "12500124036", "241250110072 of 2024-25", "KARAN RAJ"),
            new Student("A", 37, "242163209", "12500124037", "241250110075 of 2024-25", "KUMAR ANKUR"),
            new Student("A", 38, "242157089", "12500124038", "241250110076 of 2024-25", "KUMARI HEMLATA"),
            new Student("A", 39, "242076093", "12500124039", "241250110080 of 2024-25", "KUSHAGRA KUMAR"),
            new Student("A", 40, "242077095", "12500124040", "241250110081 of 2024-25", "MANSHI"),
            new Student("A", 41, "242078096", "12500124041", "241250110082 of 2024-25", "MANVI KUMARI"),
            new Student("A", 42, "242159206", "12500124042", "241250110083 of 2024-25", "MAYANK ANAND"),
            new Student("A", 43, "242079097", "12500124043", "241250110084 of 2024-25", "MAYANK RAJ"),
            new Student("A", 44, "242080098", "12500124044", "241250110085 of 2024-25", "MD AMJAD"),
            new Student("A", 45, "242085105", "12500124045", "241250110087 of 2024-25", "MD SAMEER"),
            new Student("A", 46, "242165100", "12500124046", "241250110088 of 2024-25", "MD SIBTAIN ANSARI"),
            new Student("A", 47, "242082101", "12500124047", "241250110089 of 2024-25", "MD TAUFIK RAZA"),
            new Student("A", 48, "242074091", "12500124048", "241250110078 of 2024-25", "KUNAL KUMAR"),
            new Student("A", 49, "242084103", "12500124049", "241250110091 of 2024-25", "MD ZAIN KAMAL"),
            new Student("A", 50, "242086106", "12500124050", "241250110092 of 2024-25", "MOHIT RAJ"),
            new Student("A", 51, "242088108", "12500124051", "241250110094 of 2024-25", "NEHA CHANDRA"),
            new Student("A", 52, "242090110", "12500124052", "241250110096 of 2024-25", "NIRMALYA DUTTA"),
            new Student("A", 53, "242096116", "12500124053", "241250110101 of 2024-25", "OM ADITYA"),

            // SECTION B (Sl. 54 - 107)
            new Student("B", 54, "242097117", "12500124054", "241250110102 of 2024-25", "PAWAN PRAKASH"),
            new Student("B", 55, "242160121", "12500124055", "241250110104 of 2024-25", "PRINCE RAJ"),
            new Student("B", 56, "242099122", "12500124056", "241250110105 of 2024-25", "PRINCE YADAV"),
            new Student("B", 57, "242108134", "12500124057", "241250110114 of 2024-25", "RAMISH MANZAR"),
            new Student("B", 58, "242109135", "12500124058", "241250110115 of 2024-25", "RAUNAK RAJ"),
            new Student("B", 59, "242110136", "12500124059", "241250110116 of 2024-25", "RAUNEET SINGH"),
            new Student("B", 60, "242111137", "12500124060", "241250110117 of 2024-25", "RISHAB KUMAR"),
            new Student("B", 61, "242112138", "12500124061", "241250110118 of 2024-25", "RISHABH KUMAR JHA"),
            new Student("B", 62, "242113139", "12500124062", "241250110119 of 2024-25", "RISHU KUMAR"),
            new Student("B", 63, "242168212", "12500124063", "241250110120 of 2024-25", "RITIKA KUMARI"),
            new Student("B", 64, "242114140", "12500124064", "241250110121 of 2024-25", "RIYA GUPTA"),
            new Student("B", 65, "242115141", "12500124065", "241250110122 of 2024-25", "RIYA KUMARI"),
            new Student("B", 66, "242116142", "12500124066", "241250110123 of 2024-25", "ROSHNI SHREE"),
            new Student("B", 67, "242103128", "12500124067", "241250110109 of 2024-25", "PRIYANSHU SHAHI"),
            new Student("B", 68, "242127157", "12500124068", "241250110133 of 2024-25", "SATYAM KUMAR"),
            new Student("B", 69, "242128158", "12500124069", "241250110134 of 2024-25", "SATYAM KUMAR DEO"),
            new Student("B", 70, "242138177", "12500124070", "241250110143 of 2024-25", "SOURAV KUMAR"),
            new Student("B", 71, "242131163", "12500124071", "241250110137 of 2024-25", "SHAWAN CHOUHAN"),
            new Student("B", 72, "242132165", "12500124072", "241250110138 of 2024-25", "SHIVAM PANDEY"),
            new Student("B", 73, "242135171", "12500124073", "241250110140 of 2024-25", "SONAM SONI"),
            new Student("B", 74, "242146190", "12500124074", "241250110152 of 2024-25", "SUMIT KUMAR PANDEY"),
            new Student("B", 75, "242152200", "12500124075", "241250110156 of 2024-25", "VISHAL KUMAR"),
            new Student("B", 76, "242121147", "12500124076", "241250110127 of 2024-25", "SACHIN KUMAR"),
            new Student("B", 77, "242123149", "12500124077", "241250110129 of 2024-25", "SAGAR MODI"),
            new Student("B", 78, "242093113", "12500124078", "241250110099 of 2024-25", "NITISH KUMAR"),
            new Student("B", 79, "242066079", "12500124079", "241250110066 of 2024-25", "GULSHAN KUMAR"),
            new Student("B", 80, "242034042", "12500124080", "241250110035 of 2024-25", "ARYAN SHARMA"),
            new Student("B", 81, "242083102", "12500124081", "241250110090 of 2024-25", "MD UMAIR ALAM"),
            new Student("B", 82, "242073090", "12500124082", "241250110077 of 2024-25", "KUMUD RAJ"),
            new Student("B", 83, "242156204", "12500124083", "241250110073 of 2024-25", "KHUSHI KUMARI"),
            new Student("B", 84, "242166211", "12500124084", "241250110095 of 2024-25", "NIRMAL RAJ"),
            new Student("B", 85, "242118144", "12500124085", "241250110125 of 2024-25", "ROUSHAN KUMAR"),
            new Student("B", 86, "242153201", "12500124086", "241250110157 of 2024-25", "VIVEK KUMAR"),
            new Student("B", 87, "242036045", "12500124087", "241250110037 of 2024-25", "ASHIKA SANRAJ"),
            new Student("B", 88, "242007008", "12500124088", "241250110008 of 2024-25", "ABHISHEK KUMAR"),
            new Student("B", 89, "242038047", "12500124089", "241250110038 of 2024-25", "ASHISH KUMAR"),
            new Student("B", 90, "242051062", "12500124090", "241250110049 of 2024-25", "CHANDAN KUMAR(S/O RAJENDRA KUMAR)"),
            new Student("B", 91, "242145189", "12500124091", "241250110151 of 2024-25", "SUMIT KUMAR MAHATO"),
            new Student("B", 92, "242072088", "12500124092", "241250110074 of 2024-25", "KRISH HARRY"),
            new Student("B", 93, "242070085", "12500124093", "241250110071 of 2024-25", "KABERI SAHIS"),
            new Student("B", 94, "242102127", "12500124094", "241250110108 of 2024-25", "PRIYANSHU"),
            new Student("B", 95, "242104130", "12500124095", "241250110110 of 2024-25", "PUSHPAJA ROY CHOUDHURY"),
            new Student("B", 96, "242105131", "12500124096", "241250110111 of 2024-25", "RAHUL KUMAR YADAV"),
            new Student("B", 97, "242106132", "12500124097", "241250110112 of 2024-25", "RAJDEEP ROY"),
            new Student("B", 98, "242091111", "12500124098", "241250110097 of 2024-25", "NISCHAYATA BISWAS"),
            new Student("B", 99, "242087107", "12500124099", "241250110093 of 2024-25", "MONOTOSH GHOSH"),
            new Student("B", 100, "242075092", "12500124100", "241250110079 of 2024-25", "KUNAL MAHATO"),
            new Student("B", 101, "242098119", "12500124101", "241250110103 of 2024-25", "PRATHAMA MAZUMDAR"),
            new Student("B", 102, "242100123", "12500124102", "241250110106 of 2024-25", "PRITAM DAS"),
            new Student("B", 103, "242101124", "12500124103", "241250110107 of 2024-25", "PRITAM GHOSH"),
            new Student("B", 104, "242068083", "12500124104", "241250110069 of 2024-25", "JIT BHOURA"),
            new Student("B", 105, "242069084", "12500124105", "241250110070 of 2024-25", "JOYMALYA DAS"),
            new Student("B", 106, "242059071", "12500124106", "241250110060 of 2024-25", "DILSHAD HUSSAIN"),
            new Student("B", 107, "242052063", "12500124107", "241250110051 of 2024-25", "DEBANJAN DATTA(S/O J. Datta)"),

            // SECTION C (Sl. 108 - 158)
            new Student("C", 108, "242061074", "12500124108", "241250110062 of 2024-25", "FAIZ AHMED"),
            new Student("C", 109, "242063076", "12500124109", "241250110063 of 2024-25", "GAURAV SINGH"),
            new Student("C", 110, "242167065", "12500124110", "241250110053 of 2024-25", "DEBANJAN ROY"),
            new Student("C", 111, "242054066", "12500124111", "241250110054 of 2024-25", "DEBASHRITA MANDAL"),
            new Student("C", 112, "242055067", "12500124112", "241250110055 of 2024-25", "DEBAYAN PAUL"),
            new Student("C", 113, "242056068", "12500124113", "241250110056 of 2024-25", "DEBDIBAKAR KUNDU"),
            new Student("C", 114, "242057069", "12500124114", "241250110057 of 2024-25", "DEEP MANNA"),
            new Student("C", 115, "242058070", "12500124115", "241250110058 of 2024-25", "DEEP PAL"),
            new Student("C", 116, "242130161", "12500124116", "241250110136 of 2024-25", "SHAMMA PARWEEN"),
            new Student("C", 117, "242147192", "12500124117", "241250110153 of 2024-25", "SURESH KOLEY"),
            new Student("C", 118, "242136173", "12500124118", "241250110141 of 2024-25", "SOUMIK GHOSH"),
            new Student("C", 119, "242133167", "12500124119", "241250110139 of 2024-25", "SHYAMAPADA DHAN"),
            new Student("C", 120, "242124152", "12500124120", "241250110130 of 2024-25", "SANCHARI RAY"),
            new Student("C", 121, "242125154", "12500124121", "241250110131 of 2024-25", "SANGEETA TAPADAR"),
            new Student("C", 122, "242126155", "12500124122", "241250110132 of 2024-25", "SANGRAM DATTA"),
            new Student("C", 123, "242139178", "12500124123", "241250110144 of 2024-25", "SOURAV MAL"),
            new Student("C", 124, "242140179", "12500124124", "241250110145 of 2024-25", "SOUVIK BHATTACHARJEE"),
            new Student("C", 125, "242141180", "12500124125", "241250110146 of 2024-25", "SOUVIK DUTTA"),
            new Student("C", 126, "242150195", "12500124126", "241250110147 of 2024-25", "SOWKAT SAHIL"),
            new Student("C", 127, "242142185", "12500124127", "241250110148 of 2024-25", "SUDHINDRA NATH GHOSH"),
            new Student("C", 128, "242143186", "12500124128", "241250110149 of 2024-25", "SUDIPTA BANERJEE"),
            new Student("C", 129, "242144187", "12500124129", "241250110150 of 2024-25", "SUDIPTA MONDAL"),
            new Student("C", 130, "242151198", "12500124130", "241250110155 of 2024-25", "TIYASHA CHATTERJEE"),
            new Student("C", 131, "242046057", "12500124131", "241250110045 of 2024-25", "BISHNUPADA DEY"),
            new Student("C", 132, "242047058", "12500124132", "241250110046 of 2024-25", "BISWARUP MANDAL"),
            new Student("C", 133, "242040050", "12500124133", "241250110040 of 2024-25", "AYUSH KUMAR(S/O B.K. Singh)"),
            new Student("C", 134, "242018024", "12500124134", "241250110019 of 2024-25", "AMAN ARYAN"),
            new Student("C", 135, "242027033", "12500124135", "241250110029 of 2024-25", "ANUNITA BANERJEE"),
            new Student("C", 136, "242028034", "12500124136", "241250110030 of 2024-25", "ANUSKA BANERJEE"),
            new Student("C", 137, "242029035", "12500124137", "241250110031 of 2024-25", "ARGHADEEP SARKAR"),
            new Student("C", 138, "242030036", "12500124138", "241250110032 of 2024-25", "ARITRA NAYAK"),
            new Student("C", 139, "242021027", "12500124139", "241250110022 of 2024-25", "ANINDITA CHOWDHURY"),
            new Student("C", 140, "242022028", "12500124140", "241250110023 of 2024-25", "ANIRUDDHA MUKHERJEE"),
            new Student("C", 141, "242014018", "12500124141", "241250110015 of 2024-25", "ADITYA UPADHYAY"),
            new Student("C", 142, "242015020", "12500124142", "241250110016 of 2024-25", "AISHIK MUKHERJEE"),
            new Student("C", 143, "242033041", "12500124143", "241250110034 of 2024-25", "ARYAN PRADHAN"),
            new Student("C", 144, "242122148", "12500124144", "241250110128 of 2024-25", "SAGAR KUMAR LAHA"),
            new Student("C", 145, "242081099", "12500124145", "241250110086 of 2024-25", "MD JUNAID DEWAN"),
            new Student("C", 146, "242095115", "12500124146", "241250110100 of 2024-25", "NOOR JAHAN KHATUN"),
            new Student("C", 147, "242092112", "12500124147", "241250110098 of 2024-25", "NISITA BASAK"),
            new Student("C", 148, "242107133", "12500124148", "241250110113 of 2024-25", "RAJDIP CHAUDHURY"),
            new Student("C", 149, "242117143", "12500124149", "241250110124 of 2024-25", "ROUNAK YADAV"),
            new Student("C", 150, "242164210", "12500124150", "241250110059 of 2024-25", "DEV CHHETRI"),
            new Student("C", 151, "242137174", "12500124151", "241250110142 of 2024-25", "SOUMOJIT CHARCHARI"),
            new Student("C", 152, "242048059", "12500124152", "241250110047 of 2024-25", "BRISHTI GARAI"),
            new Student("C", 153, "242043053", "12500124153", "241250110043 of 2024-25", "BARSHA KHAN"),
            new Student("C", 154, "242031039", "12500124154", "241250110033 of 2024-25", "ARPITA HALDER"),
            new Student("C", 155, "242149194", "12500124155", "241250110154 of 2024-25", "SUSANTA MANDAL"),
            new Student("C", 156, "242129160", "12500124156", "241250110135 of 2024-25", "SAYANTAN HALDER"),
            new Student("C", 157, "242120146", "12500124157", "241250110126 of 2024-25", "RUPAM RANA"),
            new Student("C", 158, "242094114", "12500124158", "241250110209 of 2024-25", "NITISH KUMAR SAH")
        );
        studentRepo.saveAll(students);
    }

    public List<Student> getStudentsBySection(String section) {
        return studentRepo.findBySectionOrderBySerialNoAsc(section.toUpperCase());
    }

   @Transactional
    public Map<String, Object> submitSectionAttendance(
            String section, String subject, LocalDate date, Set<Long> presentStudentIds) {
        // Replace existing records for this section + subject + date so edits never duplicate
        attendanceRepository.deleteByStudentSectionAndSubjectAndDate(section, subject, date);

        List<Student> sectionStudents = studentRepository.findBySectionOrderBySerialNoAsc(section);
        int presentCount = 0;

        for (Student student : sectionStudents) {
            boolean isPresent = presentStudentIds.contains(student.getId());
            if (isPresent) presentCount++;

            AttendanceRecord record = new AttendanceRecord();
            record.setStudent(student);
            record.setSubject(subject);
            record.setDate(date);
            record.setStatus(isPresent ? "PRESENT" : "ABSENT");
            attendanceRepository.save(record);
        }

        return Map.of(
            "section", section,
            "subject", subject,
            "date", date.toString(),
            "presentCount", presentCount,
            "absentCount", sectionStudents.size() - presentCount
        );
    }

    public List<Long> getPresentStudentIds(String section, String subject, LocalDate date) {
        return attendanceRepository.findByStudentSectionAndSubjectAndDate(section, subject, date)
                .stream()
                .filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus()))
                .map(r -> r.getStudent().getId())
                .toList();
    }

    public Map<String, Object> getStudentDetailsWithCalendar(Long studentId, String subject) {
        Student student = studentRepo.findById(studentId).orElseThrow();
        List<AttendanceRecord> records = attendanceRepo.findByStudentIdAndSubjectOrderByAttendanceDateAsc(studentId, subject);

        long totalDays = records.size();
        long presentDays = records.stream().filter(AttendanceRecord::isPresent).count();
        long absentDays = totalDays - presentDays;
        double percentage = totalDays == 0 ? 0.0 : Math.round((presentDays * 10000.0 / totalDays)) / 100.0;

        String eligibilityStatus = percentage >= 80.0 ? "SAFE (80%+)"
                                 : percentage >= 75.0 ? "ELIGIBLE (75%-79.9%)"
                                 : "SHORTAGE (<75%)";

        var calendarLogs = records.stream().map(r -> Map.<String, Object>of(
            "date", r.getAttendanceDate().toString(),
            "status", r.isPresent() ? "PRESENT" : "ABSENT"
        )).toList();

        return Map.of(
            "student", student,
            "subject", subject,
            "totalDays", totalDays,
            "presentDays", presentDays,
            "absentDays", absentDays,
            "percentage", percentage,
            "eligibilityStatus", eligibilityStatus,
            "calendarLogs", calendarLogs
        );
    }
}