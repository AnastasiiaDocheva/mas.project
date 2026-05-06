package mas.project;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

public class MainContainer {
    public static void main(String[] args) {
        try {
            Runtime rt = Runtime.instance();
            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.GUI, "true"); // RMA GUI

            ContainerController mainContainer = rt.createMainContainer(profile);

            // Створюємо агентів
            AgentController manager = mainContainer.createNewAgent(
                    "manager",
                    "mas.project.ManagerAgent",
                    null
            );
            manager.start();

            for (int i = 1; i <= 3; i++) {
                AgentController worker = mainContainer.createNewAgent(
                        "worker" + i,
                        "mas.project.WorkerAgent",
                        null
                );
                worker.start();
            }

            AgentController monitor = mainContainer.createNewAgent(
                    "monitor",
                    "mas.project.MonitorAgent",
                    null
            );
            monitor.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
