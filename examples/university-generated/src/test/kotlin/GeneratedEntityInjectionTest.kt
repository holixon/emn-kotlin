package io.holixon.emn.example.faculty

import org.axonframework.test.fixture.AxonTestFixture
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class GeneratedEntityInjectionTest {
  private lateinit var fixture: AxonTestFixture

  @BeforeEach
  fun setUp() {
    fixture = AxonTestFixture.with(UniversityAxonGeneratedApplication().configurer())
  }

  @Test
  fun `create initializes missing state`() {
    val id = CourseId.random()

    fixture.given().noPriorActivity()
      .`when`().command(CreateCourse(id, "Course", 42))
      .then().success().events(CourseCreated(id, "Course", 42))
  }

  @Test
  fun `create uses existing state to reject duplicates`() {
    val id = CourseId.random()

    fixture.given().event(CourseCreated(id, "Course", 42))
      .`when`().command(CreateCourse(id, "Course", 42))
      .then().exception(DuplicateCourse::class.java).noEvents()
  }

  @Test
  fun `rename uses empty state to reject missing course`() {
    val id = CourseId.random()

    fixture.given().noPriorActivity()
      .`when`().command(RenameCourse(id, "New name"))
      .then().exception(CourseDoesNotExist::class.java).noEvents()
  }
}
