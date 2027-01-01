package todo.repository.memory;

import todo.repository.TaskListRepository;
import todo.repository.TaskListRepositoryContract;

class InMemoryTaskListRepositoryTest extends TaskListRepositoryContract {
    @Override
    protected TaskListRepository createEmpty() {
        return new InMemoryTaskListRepository();
    }
}
