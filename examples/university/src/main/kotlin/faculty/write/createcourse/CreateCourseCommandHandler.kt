package io.holixon.emn.example.university.faculty.write.createcourse

import io.holixon.emn.example.university.faculty.FacultyTags
import io.holixon.emn.example.university.faculty.events.CourseCreated
import io.holixon.emn.example.university.infrastructure.DecidingState
import org.axonframework.messaging.commandhandling.annotation.CommandHandler
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.axonframework.eventsourcing.annotation.EventSourcedEntity
import org.axonframework.eventsourcing.annotation.EventSourcingHandler
import org.axonframework.eventsourcing.annotation.reflection.EntityCreator
import org.axonframework.modelling.annotation.InjectEntity
import java.util.Optional

class CreateCourseCommandHandler {

  @CommandHandler
  fun handle(command: CreateCourse, @InjectEntity(idProperty = FacultyTags.COURSE_ID) state: Optional<State>, eventAppender: EventAppender) {
    eventAppender.append(state.orElseGet { State() }.decide(command))
  }

  @EventSourcedEntity(
    tagKey = FacultyTags.COURSE_ID
  )
  class State @EntityCreator constructor() : DecidingState <CreateCourse> {

    private var created: Boolean = false

    override fun decide(command: CreateCourse): List<Any> {
      if (created) {
        return listOf()
      }
      return listOf(CourseCreated(command.courseId, command.name, command.capacity))
    }

    @EventSourcingHandler
    fun apply(event: CourseCreated): State {
      this.created = true
      return this
    }

  }
}
