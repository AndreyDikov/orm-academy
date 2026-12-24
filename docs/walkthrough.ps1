param([string]$BaseUrl = "http://127.0.0.1:8080/api")

$ErrorActionPreference = 'Stop'
function Invoke-AcademyRequest {
    param([string]$Method, [string]$Path, [hashtable]$Payload)
    $request = @{ Uri = "$BaseUrl/$Path"; Method = $Method }
    if ($Payload) {
        $request.ContentType = "application/json; charset=utf-8"
        $request.Body = ConvertTo-Json -InputObject $Payload -Depth 10
    }
    Invoke-RestMethod @request
}

$key = [guid]::NewGuid().ToString('N').Substring(0, 8)
$teacher = Invoke-AcademyRequest POST users @{name="Teacher"; email="teacher-$key@example.org"; role="TEACHER"}
$student = Invoke-AcademyRequest POST users @{name="Student"; email="student-$key@example.org"; role="STUDENT"}
$category = Invoke-AcademyRequest POST categories @{name="Backend $key"}
$course = Invoke-AcademyRequest POST courses @{
    title = "JPA workshop $key"
    description = "Object-relational mapping"
    categoryId = $category.id
    teacherId = $teacher.id
}
$module = Invoke-AcademyRequest POST "courses/$($course.id)/modules" @{title="Mapping"; orderIndex=1}
$lesson = Invoke-AcademyRequest POST "modules/$($module.id)/lessons" @{title="Identity"; content="Use @Id for a primary key."}
$enrollment = Invoke-AcademyRequest POST "courses/$($course.id)/enrollments/$($student.id)"
$task = Invoke-AcademyRequest POST "lessons/$($lesson.id)/assignments" @{
    teacherId = $teacher.id
    title = "Key"
    description = "Declare a primary key field"
    maxScore = 10
}
$work = Invoke-AcademyRequest POST "assignments/$($task.id)/submit" @{studentId=$student.id; content="@Id Long id;"}
$grade = Invoke-AcademyRequest PATCH "submissions/$($work.id)/grade" @{teacherId=$teacher.id; score=10; feedback="Correct"}
$quiz = Invoke-AcademyRequest POST "modules/$($module.id)/quiz" @{
    teacherId = $teacher.id
    title = "Check your knowledge"
    questions = @(@{
        type = "SINGLE_CHOICE"
        text = "Which annotation marks a primary key?"
        options = @(@{text="@Id"; correct=$true}, @{text="@Table"; correct=$false})
    })
}
$question = $quiz.questions[0]
$option = $question.options | Where-Object { $_.text -eq "@Id" }
$result = Invoke-AcademyRequest POST "quizzes/$($quiz.id)/attempts" @{
    studentId = $student.id
    answers = @(@{questionId=$question.id; optionIds=@($option.id)})
}
$history = Invoke-AcademyRequest GET "users/$($student.id)/results"
if ($history[0].score -ne 100 -or $grade.score -ne 10) { throw 'Unexpected grade or quiz score' }
[pscustomobject]@{
    Course = $course.title
    CourseUrl = "$BaseUrl/courses/$($course.id)"
    Enrollment = $enrollment.status
    Homework = $grade.score
    QuizPercent = $result.score
}
