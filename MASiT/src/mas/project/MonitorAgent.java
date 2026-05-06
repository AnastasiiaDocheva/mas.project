package mas.project;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class MonitorAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started.");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if ("status-update".equals(msg.getConversationId())) {
                        System.out.println("[MONITOR] " + msg.getContent());
                    }
                } else {
                    block();
                }
            }
        });
    }
}
